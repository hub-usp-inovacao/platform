<template>
  <div>
    <v-app-bar
      color="#000428"
      dark
      flat
      :height="barHeight + 'px'"
      class="bar"
    >
      <div class="bar-container">
        <div class="d-inline-flex align-center page-list auspin-desktop-only">
          <a
            v-for="item in items"
            :key="item.title"
            :href="item.href"
            target="_blank"
            :class="{ active: item.href == '/' }"
          >
            <div class="page">
              {{ item.title }}
            </div>
          </a>
        </div>
        <div class="auspin-mobile-only">
          <v-menu rounded="0" offset-y min-width="240">
            <template v-slot:activator="{ attrs, on }">
              <v-btn
                text
                class="auspin-menu-btn px-2"
                aria-label="Abrir menu de portais"
                v-bind="attrs"
                v-on="on"
              >
                <v-icon left>mdi-menu</v-icon>
                Portais
              </v-btn>
            </template>

            <v-list dense dark class="auspin-menu-list">
              <v-list-item
                v-for="item in items"
                :key="item.title"
                :href="item.href"
                target="_blank"
                :class="{ 'auspin-active': item.href == '/' }"
              >
                <v-list-item-title>{{ item.title }}</v-list-item-title>
              </v-list-item>
            </v-list>
          </v-menu>
        </div>

        <div class="d-flex">
          <div class="search-divider"></div>
          <v-menu
            rounded="0"
            offset-y
            left
            nudge-left="-4"
            :close-on-content-click="false"
          >
            <template v-slot:activator="{ attrs, on }">
              <v-btn
                class="search-icon no-background-hover"
                icon
                v-bind="attrs"
                v-on="on"
                :ripple="false"
              >
                <v-icon class="search">mdi-magnify</v-icon>
              </v-btn>
            </template>

            <div class="search-field">
              <v-text-field
                placeholder="Pesquise e aperte enter"
                class="search-input"
                flat
                solo
                dense
                v-model="search"
                prepend-icon
                @keydown.enter="searchQuery"
              >
                <template #prepend-inner>
                  <v-icon class="search" small>mdi-magnify</v-icon>
                </template>
              </v-text-field>
            </div>
          </v-menu>
        </div>
      </div>
    </v-app-bar>
  </div>
</template>

<script>
export default {
  data: () => ({
    items: [
      { title: 'AUSPIN', href: 'https://auspin.usp.br/' },
      {
        title: 'Portal do Inventor USP',
        href: 'https://uspdigital.usp.br/inventor/inicio'
      },
      { title: 'Portal de Atendimento', href: 'https://atende.inovacao.usp.br/'},
      { title: 'Hub USP Inovação', href: '/' },
    ],
    search: ""
  }),
  computed: {
    barHeight() {
      return 49;
    }
  },
  methods: {
    searchQuery() {
      const encodedQuery = encodeURIComponent(this.search.trim());
      const searchUrl = `/busca?q=${encodedQuery}`;
      window.location.href = searchUrl;
    }
  }
}
</script>


<style scoped>
@import url('https://fonts.googleapis.com/css?family=Ubuntu&display=swap');

.bar {
  box-sizing: border-box;
  box-shadow: 0 0 5px rgba(0,0,0,0.2),
    0 1px 0 rgba(255,255,255,0.15) !important;
}

.bar-container {
  width: 100%;
  max-width: 1029px;
  padding: 0 0px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.filler {
  background-color: #000428;
  box-shadow: none !important;
  border-bottom: 1px solid white;
}
.page-list {
  font-family: 'Ubuntu', 'Arial', sans-serif;
}
.page-list .page {
  padding: 14px 14px 15px 14px;
}
.page-list a {
  color: rgba(255, 255, 255, 0.7) !important;
  text-decoration: none !important;
  transition: color 0.2s ease;
  font-weight: 400;
  font-size: 16px;
}
.page-list a:hover {
  color: rgba(255, 255, 255, 1) !important;
}
.page-list a.active {
  color: rgba(255, 255, 255, 1) !important;
}
.search-icon {
  margin: 0 10px 0 5px;
}
.search-divider {
  width: 1px;
  height: 50px;
  background-color: rgba(255, 255, 255, 0.10);
}
.search-field {
  width: 340px;
  height: 68px;
  background-color: #000428;
  padding: 15px;
  color: #fff;
}
.search-input {
  border-radius: 0px !important;
  font-family: 'Ubuntu', 'Arial', sans-serif;
  font-size: 14px !important;
  border: 2px solid #ddd;
  height: 42px !important;
}
.no-background-hover::before {
   background-color: transparent !important;
}

.auspin-mobile-only {
  display: none;
}

@media (max-width: 1059px) {
  .auspin-desktop-only {
    display: none !important;
  }
  .auspin-mobile-only {
    display: flex;
    align-items: center;
  }
}

.auspin-menu-btn {
  text-transform: none;
  letter-spacing: normal;
  font-family: 'Ubuntu', 'Arial', sans-serif;
  font-size: 16px;
  font-weight: 400;
}

.auspin-menu-list {
  background-color: #000428 !important;
  font-family: 'Ubuntu', 'Arial', sans-serif;
}
.auspin-menu-list .v-list-item {
  color: rgba(255, 255, 255, 0.7) !important;
}
.auspin-menu-list .v-list-item:hover,
.auspin-menu-list .v-list-item.auspin-active {
  color: #fff !important;
}
</style>
