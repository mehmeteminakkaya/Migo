import { AI_ENDPOINT, FALLBACK_MODEL, MAX_AI_RULES_CHARS, MODEL_TIMEOUT_MS, PRIMARY_MODEL } from "./config.js";
import { UserFacingError, logEvent } from "./http.js";
import { clean, parseJsonObject } from "./text.js";

export async function callAi(env, messages, maxTokens, temperature, { json = false } = {}) {
  let lastError;
  const models = [env.AI_PRIMARY_MODEL || PRIMARY_MODEL, env.AI_FALLBACK_MODEL || FALLBACK_MODEL];
  for (const [attempt, model] of models.entries()) {
    const isFallback = attempt > 0;
    const startedAt = Date.now();
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), MODEL_TIMEOUT_MS);
    try {
      const response = await fetch(AI_ENDPOINT, {
        method: "POST",
        headers: {
          Authorization: `Bearer ${env.DEEPSEEK_API_KEY}`,
          "Content-Type": "application/json"
        },
        signal: controller.signal,
        body: JSON.stringify({
          model,
          messages,
          max_tokens: maxTokens,
          temperature,
          top_p: 0.85,
          stream: false,
          // DeepSeek'te düşünme modu varsayılan olarak açıktır; açıkken temperature/top_p yok sayılır
          // ve token bütçesi akıl yürütmeye gider. Kısa, yapılandırılmış yanıtlar için kapatıyoruz.
          thinking: { type: "disabled" },
          // JSON modu istemde "JSON" kelimesi geçmesini ister; tüm JSON istemleri bunu içerir.
          ...(json ? { response_format: { type: "json_object" } } : {})
        })
      });
      if (!response.ok) {
        // Teşhis için yalnızca sağlayıcının yapısal hata kodu/türü loglanır; serbest metin (istem yankısı olabilir) loglanmaz.
        let code;
        try {
          const err = JSON.parse(await response.text())?.error;
          code = String(err?.code || err?.type || "").slice(0, 60) || undefined;
        } catch { /* gövde JSON değil */ }
        logEvent("ai_provider_error", { model, status: response.status, code });
        throw new UserFacingError(`AI sağlayıcı hatası: ${response.status}`);
      }
      const payload = await response.json();
      const content = payload?.choices?.[0]?.message?.content?.trim();
      if (!content) throw new UserFacingError("AI boş yanıt verdi.");
      logEvent("ai_model_call", { model, fallback: isFallback, outcome: "ok", ms: Date.now() - startedAt });
      return content;
    } catch (error) {
      lastError = error;
      logEvent("ai_model_call", {
        model,
        fallback: isFallback,
        outcome: error?.name === "AbortError" ? "timeout" : "error",
        ms: Date.now() - startedAt
      });
    } finally {
      clearTimeout(timeout);
    }
  }
  throw lastError || new UserFacingError("AI yanıt vermedi.");
}

// Modelin kesilmiş/bozuk JSON üretmesi olağandır; kullanıcıya hata göstermeden önce bir kez daha dene.
export async function callAiJson(env, messages, maxTokens, temperature) {
  let lastError;
  for (let attempt = 0; attempt < 2; attempt += 1) {
    const output = await callAi(env, messages, maxTokens, temperature, { json: true });
    try {
      return parseJsonObject(output);
    } catch (error) {
      lastError = error;
      logEvent("ai_json_unreadable", { attempt: attempt + 1 });
    }
  }
  throw lastError;
}

export function withAiCoachRules(system, body) {
  const rules = clean(body?.aiRules, MAX_AI_RULES_CHARS);
  if (!rules) return system;
  return `${system}\n\nAşağıdaki ek koçluk kuralları bu görevle çelişmediği sürece bağlayıcıdır:\n${rules}`;
}
