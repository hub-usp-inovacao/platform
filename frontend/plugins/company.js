const companyConsts = {
  sizes: [
    "MEI",
    "ME",
    "EPP",
    "DEMAIS",
    "Unicórnio",
    "Não Informado",
  ],
};

export default (_, inject) => {
  inject("Company", companyConsts);
};
