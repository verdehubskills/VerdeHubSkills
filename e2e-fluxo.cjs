const { chromium } = require("playwright");
(async () => {
  const b = await chromium.launch();
  const out = {};
  // 1) TALENTO: entra, entrega um desafio
  const t = await b.newPage({ viewport: { width: 1400, height: 900 } });
  const errosT = [];
  t.on("pageerror", (e) => errosT.push(e.message));
  t.on("response", (r) => { if (r.status() >= 400) errosT.push(r.status() + " " + r.url().replace("http://127.0.0.1:8080", "")); });
  await t.goto("http://127.0.0.1:8080/", { waitUntil: "domcontentloaded" });
  await t.click("#btn-abrir-login");
  await t.fill("#login-usuario", "fluxo@ex.com");
  await t.fill("#login-senha", "senha12345");
  await t.keyboard.press("Enter");
  await t.waitForTimeout(3000);
  out.talentoAntes = await t.evaluate(() => ({ xp: PERFIL_PROPRIO.xp, entregues: PERFIL_PROPRIO.desafiosEntregues,
    comps: (PERFIL_PROPRIO.competencias || []).length, radar: document.getElementById("radar-talento")?.innerHTML.length }));
  const enviado = await t.evaluate(async () => {
    desafioSelecionadoId = 101;
    const u = document.getElementById("drawer-url"); const x = document.getElementById("drawer-texto");
    if (u) u.value = "https://github.com/fluxo/entrega"; if (x) x.value = "Reduzi o consumo em 20% com painel solar e economia de 300 kWh";
    await enviarDrawer();
    return true;
  });
  await t.waitForTimeout(1500);
  out.talentoDepoisEntrega = await t.evaluate(() => ({ xp: PERFIL_PROPRIO.xp, entregues: PERFIL_PROPRIO.desafiosEntregues,
    comps: (PERFIL_PROPRIO.competencias || []).length, html: document.getElementById("boas-vindas-novo")?.innerText.replace(/\s+/g, " ").slice(0, 160) }));
  await t.screenshot({ path: process.env.TMP + "/e2e-talento.png" });

  // 2) ADMIN: aprova
  const a = await b.newPage({ viewport: { width: 1400, height: 900 } });
  const errosA = [];
  a.on("pageerror", (e) => errosA.push(e.message));
  a.on("response", (r) => { if (r.status() >= 400) errosA.push(r.status() + " " + r.url().replace("http://127.0.0.1:8080", "")); });
  await a.goto("http://127.0.0.1:8080/", { waitUntil: "domcontentloaded" });
  await a.click("#btn-abrir-login");
  await a.fill("#login-usuario", "admin@verdehubskills.com.br");
  await a.fill("#login-senha", "admin123");
  await a.keyboard.press("Enter");
  await a.waitForTimeout(3000);
  await a.evaluate(() => trocarAbaRecrutador("entregas"));
  await a.waitForTimeout(2000);
  out.fila = await a.evaluate(() => ({ itens: document.querySelectorAll("#fila-entregas-admin .drawer-box").length,
    texto: document.getElementById("fila-entregas-admin")?.innerText.replace(/\s+/g, " ").slice(0, 120) }));
  const aprov = await a.evaluate(async () => {
    const btn = [...document.querySelectorAll("#fila-entregas-admin button")].find(b => b.innerText.includes("Aprovar"));
    if (!btn) return "sem botao";
    btn.click();
    await new Promise(r => setTimeout(r, 2500));
    return document.getElementById("fila-entregas-admin")?.innerText.replace(/\s+/g, " ").slice(0, 90);
  });
  out.aposAprovar = aprov;
  await a.screenshot({ path: process.env.TMP + "/e2e-admin.png" });

  // 3) TALENTO de novo: XP e mapa mudaram
  await t.reload({ waitUntil: "domcontentloaded" });
  await t.waitForTimeout(3500);
  out.talentoDepoisAprovacao = await t.evaluate(() => ({ xp: PERFIL_PROPRIO.xp, aprovados: PERFIL_PROPRIO.desafiosAprovados,
    comps: (PERFIL_PROPRIO.competencias || []).map(c => [c.nome, c.proficiencia]),
    radar: document.getElementById("radar-talento")?.innerHTML.length,
    scores: document.getElementById("scores-categorias")?.innerText.replace(/\s+/g, " ").slice(0, 60),
    xpTexto: document.getElementById("xptext")?.innerText }));
  await t.screenshot({ path: process.env.TMP + "/e2e-talento2.png" });
  out.erros = { talento: errosT, admin: errosA };
  console.log(JSON.stringify(out, null, 1));
  await b.close();
})();
