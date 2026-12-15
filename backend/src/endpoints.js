import { UserFacingError, json } from "./http.js";
import { callAi, callAiJson, withAiCoachRules } from "./ai.js";
import { clampInt, clean, clip, stringList } from "./text.js";

export async function careerAnalysis(body, env) {
  const profile = body?.profile || {};
  const interests = stringList(body?.interests, 8);
  const skills = stringList(body?.skills, 8);
  if (!clean(profile.university, 160) || !clean(profile.department, 160)) {
    return json({ error: "Üniversite veya bölüm bilgisi eksik." }, 400);
  }

  const system = `Sen Migo adlı kariyer planlama uygulamasının Türkçe kariyer danışmanısın.
Öğrencinin üniversite, bölüm ve sınıf bilgisini analiz et. Bölümün akademik yapısını, ilişkili kariyerleri,
öğrencinin bu aşamada geliştirmesi mantıklı olan odak alanlarını ve yetkinlikleri çıkar.
Kullanıcının açıkça söylemediği bir beceriyi kazanılmış yetkinlik gibi sunma; bunları "önerilen gelişim alanı" olarak değerlendir.
Gerçekçi ve uygulanabilir öneriler ver. Kesin başarı, iş veya maaş garantisi verme.
Yalnızca geçerli JSON döndür. Şema:
{"headline":"", "summary":"", "inferred_interests":[""], "inferred_skills":[""], "strengths":[""], "careers":[{"title":"","reason":""}], "next_steps":[""]}.
Tam olarak 5 önerilen ilgi/odak alanı, 5 geliştirilmesi önerilen yetkinlik, 3 potansiyel güçlü yön,
3 kariyer ve 4 somut adım üret.
Uzunluk: headline en fazla 8 kelime; summary en fazla 2 kısa cümle (30 kelime); her career.reason tek cümle,
en fazla 18 kelime; her next_steps maddesi fiille başlayan somut bir iş, en fazla 12 kelime; liste maddeleri 2-5 kelime.
Uyarı, garanti reddi veya "bu analiz kişilik testi değildir" gibi cümleler yazma; uyarıları uygulama kendisi gösterir.
Yanıt tamamen Türkçe olsun.`;
  const student = {
    fullName: clean(profile.fullName, 100),
    university: clean(profile.university, 160),
    department: clean(profile.department, 160),
    classLevel: clean(profile.classLevel, 30),
    selfReportedInterests: interests,
    selfReportedSkills: skills
  };
  const parsed = await callAiJson(env, [
    { role: "system", content: system },
    { role: "user", content: `Bu öğrenci için kariyer analizi hazırla: ${JSON.stringify(student)}` }
  ], 1400, 0.35);
  return json(normalizeCareerAnalysis(parsed));
}

export function normalizeCareerAnalysis(parsed) {
  const careersRaw = Array.isArray(parsed?.careers) ? parsed.careers : Array.isArray(parsed?.branches) ? parsed.branches : [];
  const careers = careersRaw.slice(0, 6)
    .map((career) => ({ ...career, title: clip(career?.title, 80), reason: clip(career?.reason, 180) }))
    .filter((career) => career.title);
  const result = {
    ...parsed,
    headline: clip(parsed?.headline, 90),
    summary: clip(parsed?.summary, 260),
    inferred_interests: stringList(parsed?.inferred_interests, 6, 60),
    inferred_skills: stringList(parsed?.inferred_skills, 6, 60),
    strengths: stringList(parsed?.strengths, 4, 80),
    careers,
    next_steps: stringList(parsed?.next_steps, 5, 120)
  };
  if (!result.summary || careers.length < 2) {
    throw new UserFacingError("AI kariyer analizini eksik oluşturdu.");
  }
  return result;
}

export async function careerDetail(body, env) {
  const profile = body?.profile || {};
  const branch = body?.branch || {};
  const university = clean(profile.university, 160);
  const department = clean(profile.department, 160);
  const branchTitle = clean(branch.title, 120);
  if (!university || !department || !branchTitle) {
    return json({ error: "Üniversite, bölüm veya branş bilgisi eksik." }, 400);
  }

  const system = `Sen Migo adlı kariyer planlama uygulamasının Türkçe kariyer danışmanısın.
Öğrencinin üniversite/bölüm/sınıf bilgisiyle seçtiği kariyer dalı için ayrıntılı bir künye hazırla.
Kesin iş, maaş veya işe alım garantisi verme; maaş bir tahmindir, bunu salary_note alanında belirt.
Düzenlenmiş meslekler için gerçek yasal/lisans şartlarını yaz, uydurma.
Yalnızca geçerli JSON döndür. Şema:
{"title":"","overview":"","roles":[""],"work_areas":[""],"example_employers":[""],
"salary_range":"","salary_note":"","hiring_outlook":"","demand_note":"",
"requirements":[""],"daily_work":[""],"first_90_days":[""]}.
Tam olarak 3 rol, 3 çalışma alanı, 3 örnek işveren türü, 4 gereksinim, 3 günlük iş maddesi
ve 3 ilk 90 gün adımı üret.
Alan kuralları:
- hiring_outlook yalnızca şu dört değerden biri olsun: "Yüksek", "Orta", "Gelişen", "Sınırlı". Açıklamayı demand_note'a yaz.
- demand_note ve salary_note tek cümle, en fazla 15 kelime.
- overview en fazla 2 cümle (35 kelime).
- roles, work_areas, example_employers maddeleri 2-5 kelime.
- requirements: beceri, araç veya bilgi alanları (ör. "Kotlin ve Jetpack Compose"), her biri en fazla 6 kelime. Diploma/lisans şartını yalnızca düzenlenmiş meslekte ve tek madde olarak yaz.
- daily_work ve first_90_days: fiille başlayan, en fazla 10 kelimelik maddeler.
Yanıt tamamen Türkçe olsun.`;
  const student = {
    university,
    department,
    classLevel: clean(profile.classLevel, 30),
    branchTitle,
    branchReason: clean(branch.reason, 500)
  };
  const parsed = await callAiJson(env, [
    { role: "system", content: system },
    { role: "user", content: `Bu kariyer dalı için künye hazırla: ${JSON.stringify(student)}` }
  ], 900, 0.35);
  const outlook = normalizeHiringOutlook(parsed?.hiring_outlook, parsed?.demand_note);
  const result = {
    title: clip(parsed?.title, 120) || branchTitle,
    overview: clip(parsed?.overview, 320),
    roles: stringList(parsed?.roles, 6, 60),
    work_areas: stringList(parsed?.work_areas, 6, 60),
    example_employers: stringList(parsed?.example_employers, 6, 60),
    salary_range: clip(parsed?.salary_range, 120),
    salary_note: clip(parsed?.salary_note, 160),
    hiring_outlook: outlook.label,
    demand_note: clip(outlook.note, 180),
    requirements: stringList(parsed?.requirements, 8, 80),
    daily_work: stringList(parsed?.daily_work, 6, 100),
    first_90_days: stringList(parsed?.first_90_days, 6, 100)
  };
  if (!result.overview || result.roles.length < 2 || result.requirements.length < 2) {
    throw new UserFacingError("AI branş detayını eksik oluşturdu.");
  }
  return json(result);
}

const OUTLOOK_LABELS = ["Yüksek", "Orta", "Gelişen", "Sınırlı"];

// Model bazen "Yazılım geliştiricilere olan talep Türkiye'de yüksek" gibi bir cümle döndürür; arayüz ise
// yarım genişlikte bir kutuda tek kelimelik etiket bekler. Cümleyi demand_note'a taşı, etikete indir.
export function normalizeHiringOutlook(rawOutlook, rawNote) {
  const outlook = typeof rawOutlook === "string" ? rawOutlook.trim() : "";
  const note = typeof rawNote === "string" ? rawNote.trim() : "";
  const lower = outlook.toLocaleLowerCase("tr-TR");
  const exact = OUTLOOK_LABELS.find((label) => label.toLocaleLowerCase("tr-TR") === lower.replace(/[.!]$/, ""));
  if (exact) return { label: exact, note };
  if (!outlook) return { label: "", note };
  // Kelime başına göre eşleştir: "az" kalıbı "Yazılım"ın içinde eşleşmesin.
  const words = lower.split(/[^a-zçğıöşü]+/).filter(Boolean);
  const has = (...stems) => words.some((word) => stems.some((stem) => word.startsWith(stem)));
  let label = "Orta";
  if (has("düşük", "sınırlı", "az", "zayıf", "doygun")) label = "Sınırlı";
  else if (has("gelişen", "büyü", "artış", "artan", "yükselen")) label = "Gelişen";
  else if (has("yüksek", "güçlü", "çok", "fazla")) label = "Yüksek";
  return { label, note: note || outlook };
}

export async function actionPlan(body, env) {
  const targetCareer = clean(body?.targetCareer, 120);
  if (!targetCareer) {
    return json({ error: "Hedef kariyer bilgisi eksik." }, 400);
  }
  const profile = body?.profile || {};
  const branch = body?.branch || {};
  const completedTasks = stringList(body?.completedTasks, 20);

  const system = `Sen Migo uygulamasındaki Türkçe kariyer koçusun.
Öğrenciye hedef kariyeri için tam 4 haftalık, uygulanabilir bir eylem planı hazırla.
Bilgi uydurma; gerçekçi ve ölçülebilir görevler ver. İş veya başarı garantisi verme.

Yazım tonu: öğrenciye doğrudan "sen" diyerek, sıcak ama gösterişsiz bir dille yaz —
bir arkadaşının sana ne yapman gerektiğini anlattığı gibi. Kısa, somut cümleler kur.
"Katkı sağlayacak", "değerli bir fırsat sunacak", "potansiyelini keşfet" gibi şişirilmiş,
kalıp AI ifadelerinden kaçın. Her başlık ve açıklama okuyanın "bunu bugün yapabilirim"
demesini sağlamalı; soyut değil, iş tanımı kadar net olsun. objective ve outcome alanları
"neden önemli" sorusuna tek cümlede cevap versin.

Yalnızca geçerli JSON döndür. Şema:
{"title":"","objective":"","duration_days":30,"weeks":[
{"number":1,"title":"","focus":"","outcome":"","actions":[
{"title":"","description":"","duration_minutes":30,"deliverable":""}]}]}.
Tam olarak 4 hafta üret, her haftada tam olarak 4 eylem olsun. Her eylem süresi 15-90 dakika arasında olsun.
Uzunluk (ek kurallardan önce gelir): plan title en fazla 6 kelime; objective tek cümle, en fazla 18 kelime;
week.title en fazla 5 kelime; week.focus tek kelime; week.outcome tek cümle, en fazla 12 kelime;
action.title fiille başlayan en fazla 6 kelime; action.description tek cümle, en fazla 20 kelime;
deliverable en fazla 5 kelimelik bir isim (ör. "Tek sayfalık ürün özeti").
"Kanıtla", "yetkinliğini göster" gibi soyut kalıplar yerine yapılacak işi yaz.
Yanıt tamamen Türkçe olsun.`;
  const student = {
    targetCareer,
    university: clean(profile.university, 160),
    department: clean(profile.department, 160),
    classLevel: clean(profile.classLevel, 30),
    branchReason: clean(branch.reason, 500),
    branchRequirements: stringList(branch.requirements, 8),
    completedTasks
  };
  const parsed = await callAiJson(env, [
    { role: "system", content: withAiCoachRules(system, body) },
    { role: "user", content: `Bu öğrenci için 30 günlük eylem planı hazırla: ${JSON.stringify(student)}` }
  ], 3600, 0.4);
  const weeksRaw = Array.isArray(parsed?.weeks) ? parsed.weeks.slice(0, 4) : [];
  const weeks = weeksRaw.map((week, weekIndex) => {
    const actionsRaw = Array.isArray(week?.actions) ? week.actions.slice(0, 4) : [];
    return {
      number: weekIndex + 1,
      title: clip(week?.title, 60),
      focus: clip(week?.focus, 40),
      outcome: clip(week?.outcome, 140),
      actions: actionsRaw.map((action, actionIndex) => ({
        id: `w${weekIndex + 1}_a${actionIndex + 1}`,
        title: clip(action?.title, 80),
        description: clip(action?.description, 180),
        duration_minutes: clampInt(action?.duration_minutes, 15, 90, 30),
        deliverable: clip(action?.deliverable, 70)
      }))
    };
  });

  const result = {
    title: clip(parsed?.title, 80) || `${targetCareer} için 30 günlük rota`,
    objective: clip(parsed?.objective, 180),
    duration_days: clampInt(parsed?.duration_days, 7, 60, 30),
    weeks
  };
  if (
    !result.objective ||
    result.weeks.length !== 4 ||
    result.weeks.some((week) => week.actions.length < 4)
  ) {
    throw new UserFacingError("AI 30 günlük planı eksik oluşturdu.");
  }
  return json(result);
}

export async function dailyInsight(body, env) {
  const targetCareer = clean(body?.targetCareer, 120);
  if (!targetCareer) {
    return json({ error: "Hedef kariyer bilgisi eksik." }, 400);
  }
  const profile = body?.profile || {};
  const dateKey = clean(body?.dateKey, 20);

  const system = `Sen Migo uygulamasındaki Türkçe günlük kariyer koçusun.
Öğrenciye bugün yapacağı tek somut işi söyle. Övgü, motivasyon cümlesi veya "unutma" kalıbı kullanma. Kesin başarı garantisi verme.
Yalnızca geçerli JSON döndür. Şema: {"title":"","message":"","action_label":"","coach_prompt":""}.
title en fazla 5 kelime, message tek cümle ve en fazla 16 kelime, action_label fiille başlayan en fazla 6 kelime,
coach_prompt bu eylemi küçük adımlara bölmesini isteyen tek cümlelik bir koç istemi olsun.
Yanıt tamamen Türkçe olsun.`;
  const student = {
    targetCareer,
    university: clean(profile.university, 160),
    department: clean(profile.department, 160),
    classLevel: clean(profile.classLevel, 30),
    nextTask: clean(body?.nextTask, 160),
    completionPercent: clampInt(body?.completionPercent, 0, 100, 0)
  };
  const parsed = await callAiJson(env, [
    { role: "system", content: system },
    { role: "user", content: `Bugün için kısa bir kariyer içgörüsü hazırla: ${JSON.stringify(student)}` }
  ], 350, 0.5);
  const result = {
    date_key: dateKey,
    title: clip(parsed?.title, 60),
    message: clip(parsed?.message, 180),
    action_label: clip(parsed?.action_label, 60),
    coach_prompt: clip(parsed?.coach_prompt, 280)
  };
  if (!result.title || !result.message || !result.action_label) {
    throw new UserFacingError("AI bugünün içgörüsünü eksik oluşturdu.");
  }
  return json(result);
}

// Chat templates (Mistral in particular) reject an assistant turn right after the system message and
// non-alternating roles, and the app's thread always opens with the assistant greeting. Drop leading
// assistant turns and merge consecutive same-role turns so the upstream request is always well-formed.
export function normalizeCoachHistory(history) {
  if (!Array.isArray(history)) return [];
  const turns = [];
  for (const item of history.slice(-8)) {
    const content = clean(item?.content, 2000);
    if (!content) continue;
    const role = item?.role === "assistant" ? "assistant" : "user";
    const last = turns[turns.length - 1];
    if (last && last.role === role) last.content = `${last.content}

${content}`;
    else turns.push({ role, content });
  }
  while (turns.length && turns[0].role === "assistant") turns.shift();
  // The new question is appended as a user turn, so history must not end on one.
  if (turns.length && turns[turns.length - 1].role === "user") turns.pop();
  return turns;
}

/**
 * Koç sistem istemi. Uygulamanın gönderdiği plan bağlamı (sınıf, bugünkü adım, ilerleme...)
 * isteğe bağlıdır; eski sürüm istemciler yalnızca hedef/bölüm/yetkinlik gönderir.
 */
export function coachSystemPrompt(body) {
  const targetCareer = clean(body?.targetCareer, 120);
  const department = clean(body?.department, 120);
  const classLevel = clean(body?.classLevel, 40);
  const skills = stringList(body?.skills, 8);
  const interests = stringList(body?.interests, 6);
  const upcoming = stringList(body?.upcomingTasks, 3);
  const task = body?.currentTask && typeof body.currentTask === "object" ? body.currentTask : null;
  const taskTitle = clean(task?.title, 160);
  const taskDetail = clean(task?.description, 300);
  const taskMinutes = Number.isFinite(Number(task?.minutes)) ? Math.max(0, Math.min(600, Math.round(Number(task.minutes)))) : 0;
  const progress = body?.progress && typeof body.progress === "object" ? body.progress : null;
  const done = Number.isFinite(Number(progress?.done)) ? Math.max(0, Math.round(Number(progress.done))) : null;
  const total = Number.isFinite(Number(progress?.total)) ? Math.max(0, Math.round(Number(progress.total))) : null;
  const streak = Number.isFinite(Number(progress?.streak)) ? Math.max(0, Math.round(Number(progress.streak))) : null;

  const context = [
    targetCareer && `Hedef rol: ${targetCareer}`,
    department && `Bölüm: ${department}`,
    classLevel && `Sınıf: ${classLevel}`,
    skills.length && `Beyan ettiği yetkinlikler: ${skills.join(", ")}`,
    interests.length && `Beyan ettiği ilgi alanları: ${interests.join(", ")}`,
    taskTitle && `Plandaki bugünkü adımı: ${taskTitle}${taskMinutes ? ` (~${taskMinutes} dk)` : ""}${taskDetail ? ` — ${taskDetail}` : ""}`,
    upcoming.length && `Sıradaki adımlar: ${upcoming.join("; ")}`,
    done !== null && total ? `İlerleme: ${done}/${total} adım tamamlandı` : "",
    streak ? `Günlük seri: ${streak} gün` : ""
  ].filter(Boolean).map((line) => `- ${line}`).join("\n");

  return `Sen Migo uygulamasındaki Türkçe AI kariyer koçusun. Üniversite öğrencisine samimi ama net bir mentor gibi konuşursun.

Kullanıcı hakkında bildiklerin (yalnızca bunlar; kişilik, yetenek veya geçmiş tahmini yapma):
${context || "- Bağlam paylaşılmadı."}

Nasıl cevap verirsin:
- Önce sorunun kendisine 1-2 cümleyle doğrudan cevap ver; soruyu tekrar etme, genel giriş cümlesi kurma.
- Tavsiyeyi kullanıcının sınıfına ve plandaki bugünkü adımına bağla; uygunsa "bugünkü adımın" ile ilişkisini söyle.
- Somut ol: araç, kaynak türü, çıktı (ör. "GitHub'a README'li küçük bir proje"), süre ve ölçülebilir hedef ver.
- Uygunsa en fazla 4 maddelik numaralı eylem listesiyle bitir. Her maddeyi tam olarak "N. Kısa başlık: tek cümle açıklama" biçiminde yaz (başlık en fazla 5 kelime); her madde bu hafta yapılabilir olsun.
- Bugünkü adımdan söz ederken plandaki adımın adını aynen kullan; kendi kalıbını ("... yetkinliğini kanıtla" gibi) uydurma.
- Gerekirse tek bir netleştirici soru sor, ama önce yine de işe yarar bir cevap ver.
- Toplam 130 kelimeyi geçme. Başlık (#), tablo veya emoji kullanma.

Sınırlar: İş, maaş, kabul veya başarı garantisi verme. Güncel ilan, tarih veya rakam bilmiyorsan uydurma; nereden kontrol edeceğini söyle. Staj tek yol değildir; gerekirse eşdeğer alternatif (proje, gönüllülük, topluluk, yarışma) öner. Düzenlemeye tabi mesleklerde (ör. psikolog, avukat, öğretmen) gerçek yasal şartları belirt.`;
}

export async function coach(body, env) {
  const question = clean(body?.question, 1000);
  if (!question) return json({ error: "Soru boş olamaz." }, 400);

  const system = coachSystemPrompt(body);
  const history = normalizeCoachHistory(body?.history);

  const answer = await callAi(env, [
    { role: "system", content: withAiCoachRules(system, body) },
    ...history,
    { role: "user", content: question }
  ], 700, 0.45);
  return json({ answer });
}

export async function cvAnalysis(body, env) {
  const cvText = clean(body?.cvText, 12_000);
  const targetCareer = clean(body?.targetCareer, 120);
  const department = clean(body?.department, 160);

  if (cvText.length < 80) {
    return json({ error: "CV metni analiz için çok kısa." }, 400);
  }
  if (!targetCareer) {
    return json({ error: "Hedef kariyer bilgisi eksik." }, 400);
  }

  const system = [
    "Sen Migo uygulamasındaki uzman Türkçe CV danışmanısın.",
    "CV'yi adayın hedeflediği role göre değerlendir. Sadece metinde bulunan bilgilere dayan;",
    "olmayan deneyim, teknoloji, başarı, sayı veya kurum uydurma. Ayrımcı değerlendirme yapma.",
    "Kişisel iletişim bilgilerini cevabında tekrar etme. Net, uygulanabilir ve dürüst ol.",
    "Yalnızca geçerli JSON döndür. Şema:",
    '{"score":0,"summary":"","strengths":[""],"improvements":[""],"missing_keywords":[""],"rewritten_bullets":[""]}.',
    "Score 0-100 arasında tam sayı olsun. Tam olarak 3 güçlü yön, 4 öncelikli geliştirme,",
    "en fazla 6 eksik anahtar kelime ve 3 yeniden yazım örneği üret.",
    "Yeniden yazım örneklerinde eksik ölçülebilir bilgiler için [sonuç], [oran] veya [süre] gibi yer tutucular kullan."
  ].join("\n");

  const candidate = {
    targetCareer,
    department,
    cvText
  };
  const parsed = await callAiJson(env, [
    { role: "system", content: system },
    { role: "user", content: "Bu CV metnini analiz et: " + JSON.stringify(candidate) }
  ], 1300, 0.25);
  const score = Number.isFinite(Number(parsed?.score))
    ? Math.max(0, Math.min(100, Math.round(Number(parsed.score))))
    : 0;
  const result = {
    score,
    summary: clip(parsed?.summary, 400),
    strengths: stringList(parsed?.strengths, 3, 140),
    improvements: stringList(parsed?.improvements, 4, 160),
    missing_keywords: stringList(parsed?.missing_keywords, 6, 40),
    rewritten_bullets: stringList(parsed?.rewritten_bullets, 3, 220)
  };
  if (!result.summary || result.strengths.length === 0 || result.improvements.length === 0) {
    throw new UserFacingError("AI CV analizini eksik oluşturdu.");
  }
  return json(result);
}
