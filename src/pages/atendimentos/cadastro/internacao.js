const campo = id => document.getElementById(id);
const formulario = document.querySelector("form.painel");
const salvar = formulario.querySelector("button");
const internacao = campo("tipo-internacao");

async function carregarOpcoes() {
  const [pacientes, profissionais, quartos] = await Promise.all([
    requisitar("/pacientes"),
    requisitar("/profissionais"),
    requisitar("/quartos?situacao=DISPONIVEL"),
  ]);
  for (const paciente of pacientes) campo("pac").add(new Option(paciente.nome, paciente.id));
  for (const medico of profissionais) campo("prof").add(new Option(medico.nome, medico.id));
  for (const quarto of quartos) {
    const vagas = quarto.capMax - quarto.pacientesHospitalizados.length;
    campo("quarto").add(new Option(
      quarto.numIdentificacao + " • " + quarto.tipo + " • Vagas: " + vagas, quarto.id
    ));
  }
  if (!quartos.length) campo("quarto").options[0].text = "Nenhum quarto disponível";
}

function atualizarTipo() {
  salvar.type = internacao.checked ? "submit" : "button";
  for (const id of ["pac", "prof", "quarto", "entrada", "prevista"]) {
    campo(id).required = internacao.checked;
  }
  formulario.querySelector(".so-internacao").disabled = !internacao.checked;
  campo("mensagem").textContent = "";
}

formulario.addEventListener("submit", async evento => {
  if (!internacao.checked) return;
  evento.preventDefault();
  salvar.disabled = true;
  try {
    await requisitar("/internacoes", "POST", {
      pacienteId: Number(campo("pac").value),
      profissionalId: Number(campo("prof").value),
      quartoId: Number(campo("quarto").value),
      dataEntrada: campo("entrada").value,
      horario: campo("hora-entrada").value || null,
      dataPrevistaAlta: campo("prevista").value,
      observacoes: campo("obs").value,
    });
    location.assign("../index.html?tipo=internacoes");
  } catch (erro) {
    mostrarErro(erro);
    salvar.disabled = false;
  }
});

campo("entrada").addEventListener("change", () => {
  campo("prevista").min = campo("entrada").value;
});
formulario.querySelectorAll('input[type="radio"]').forEach(opcao => {
  opcao.addEventListener("change", atualizarTipo);
});
atualizarTipo();
carregarOpcoes().catch(mostrarErro);
