async function requisitar(caminho, metodo = "GET", dados) {
  const resposta = await fetch(caminho, {
    method: metodo,
    headers: dados ? { "Content-Type": "application/json" } : {},
    body: JSON.stringify(dados),
  });
  if (!resposta.ok) {
    const erro = resposta.headers.get("content-type")?.includes("json")
      ? (await resposta.json()).message
      : await resposta.text();
    throw new Error(erro || "Não foi possível concluir a operação.");
  }
  return resposta.json();
}

function mostrarErro(erro) {
  document.querySelector("#mensagem").textContent =
    erro instanceof TypeError ? "Não foi possível acessar a API do hospital." : erro.message;
}
