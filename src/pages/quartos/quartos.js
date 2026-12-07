const campo = id => document.getElementById(id);
const cadastro = document.querySelector("form.painel");

async function salvar(evento) {
  evento.preventDefault();
  const botao = cadastro.querySelector("button");
  botao.disabled = true;
  try {
    await requisitar("/quartos", "POST", {
      numIdentificacao: campo("num").valueAsNumber,
      andar: campo("andar").valueAsNumber,
      capMax: campo("cap").valueAsNumber,
      tipo: campo("tipo").value,
    });
    location.assign("index.html");
  } catch (erro) {
    mostrarErro(erro);
    botao.disabled = false;
  }
}

async function carregarQuartos() {
  const quartos = await requisitar("/quartos");
  const andar = campo("f-andar");
  const situacao = campo("f-sit");
  const andares = new Set(quartos.map(q => q.andar));
  for (const numero of [...andares].sort((a, b) => a - b)) {
    andar.add(new Option(numero + "º andar", numero));
  }

  function listar() {
    const tabela = document.querySelector("tbody");
    tabela.replaceChildren();
    for (const q of quartos) {
      if (andar.value && Number(andar.value) !== q.andar) continue;
      if (situacao.value && situacao.value !== q.situacao) continue;
      const linha = tabela.insertRow();
      const ocupados = q.pacientesHospitalizados.length;
      for (const valor of [q.numIdentificacao, q.andar + "º andar", q.tipo, q.capMax, ocupados + " de " + q.capMax]) {
        linha.insertCell().textContent = valor;
      }
      const etiqueta = document.createElement("span");
      const livre = q.situacao === "DISPONIVEL";
      etiqueta.className = livre ? "status disponivel" : "status ocupado";
      etiqueta.textContent = livre ? "Disponível" : "Ocupado";
      linha.insertCell().append(etiqueta);
    }
    campo("mensagem").textContent = tabela.rows.length ? "" : "Nenhum quarto encontrado.";
  }

  document.querySelector(".filtro").addEventListener("change", listar);
  listar();
}

if (cadastro) {
  cadastro.addEventListener("submit", salvar);
} else {
  carregarQuartos().catch(mostrarErro);
}
