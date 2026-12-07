const tabela = document.querySelector("tbody");
const paciente = document.querySelector("#f-pac");
const tipo = document.querySelector("#f-tipo");
const situacao = document.querySelector("#f-status");
const mensagem = document.querySelector("#mensagem");

function dataBR(data) {
  return data.split("-").reverse().join("/");
}

function formularioAlta(registro) {
  const form = document.createElement("form");
  const data = document.createElement("input");
  data.type = "date";
  data.required = true;
  data.min = registro.dataEntrada;
  data.setAttribute("aria-label", "Data de alta de " + registro.paciente.nome);
  const botao = document.createElement("button");
  botao.className = "botao";
  botao.textContent = "Registrar alta";
  form.append(data, botao);
  form.addEventListener("submit", async evento => {
    evento.preventDefault();
    botao.disabled = true;
    try {
      await requisitar("/internacoes/" + registro.id + "/alta", "PATCH", { dataAlta: data.value });
      location.assign("index.html?tipo=internacoes");
    } catch (erro) {
      mostrarErro(erro);
      botao.disabled = false;
    }
  });
  return form;
}

function filtrar() {
  let visiveis = 0;
  for (const linha of tabela.rows) {
    const celulas = linha.cells;
    const modalidade = celulas[2].textContent === "Internação" ? "Internações" : "Consultas";
    linha.hidden = (tipo.selectedIndex > 0 && tipo.value !== modalidade)
      || (paciente.selectedIndex > 0 && paciente.value !== celulas[1].textContent)
      || (situacao.selectedIndex > 0 && situacao.value !== celulas[5].textContent);
    if (!linha.hidden) visiveis++;
  }
  mensagem.textContent = visiveis ? "" : "Nenhum atendimento encontrado.";
}

async function carregarInternacoes() {
  const registros = await requisitar("/internacoes");
  const nomes = new Set(Array.from(paciente.options, opcao => opcao.text));
  for (const registro of registros) {
    const nome = registro.paciente.nome;
    if (!nomes.has(nome)) {
      paciente.add(new Option(nome, nome));
      nomes.add(nome);
    }
    const linha = tabela.insertRow();
    const alta = registro.dataEfetAlta;
    const detalhe = "Quarto " + registro.quarto.numIdentificacao +
      (alta ? " • Alta em " + dataBR(alta) : " • Alta prevista em " + dataBR(registro.dataPrevistaAlta));
    for (const valor of [dataBR(registro.dataEntrada), nome, "Internação",
                         registro.profissional.nome, detalhe, alta ? "Alta registrada" : "Internação ativa"]) {
      linha.insertCell().textContent = valor;
    }
    const acao = linha.insertCell();
    if (!alta) acao.append(formularioAlta(registro));
  }
  filtrar();
}

if (new URLSearchParams(location.search).get("tipo") === "internacoes") tipo.value = "Internações";
document.querySelector(".filtro").addEventListener("change", filtrar);
carregarInternacoes().catch(mostrarErro);
