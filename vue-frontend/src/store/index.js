import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    currentDiagram: null,
    diagrams: [],
    selectedShape: null,
    canvasElements: []
  },
  mutations: {
    SET_CURRENT_DIAGRAM(state, diagram) {
      state.currentDiagram = diagram
    },
    SET_DIAGRAMS(state, diagrams) {
      state.diagrams = diagrams
    },
    SET_SELECTED_SHAPE(state, shape) {
      state.selectedShape = shape
    },
    ADD_CANVAS_ELEMENT(state, element) {
      state.canvasElements.push(element)
    },
    UPDATE_CANVAS_ELEMENT(state, { id, data }) {
      const index = state.canvasElements.findIndex(el => el.id === id)
      if (index !== -1) {
        state.canvasElements.splice(index, 1, { ...state.canvasElements[index], ...data })
      }
    },
    REMOVE_CANVAS_ELEMENT(state, id) {
      state.canvasElements = state.canvasElements.filter(el => el.id !== id)
    },
    CLEAR_CANVAS(state) {
      state.canvasElements = []
    }
  },
  actions: {
    setCurrentDiagram({ commit }, diagram) {
      commit('SET_CURRENT_DIAGRAM', diagram)
    },
    loadDiagrams({ commit }) {
      commit('SET_DIAGRAMS', [])
    },
    setSelectedShape({ commit }, shape) {
      commit('SET_SELECTED_SHAPE', shape)
    },
    addCanvasElement({ commit }, element) {
      commit('ADD_CANVAS_ELEMENT', element)
    },
    updateCanvasElement({ commit }, payload) {
      commit('UPDATE_CANVAS_ELEMENT', payload)
    },
    removeCanvasElement({ commit }, id) {
      commit('REMOVE_CANVAS_ELEMENT', id)
    },
    clearCanvas({ commit }) {
      commit('CLEAR_CANVAS')
    }
  },
  getters: {
    currentDiagram: state => state.currentDiagram,
    diagrams: state => state.diagrams,
    selectedShape: state => state.selectedShape,
    canvasElements: state => state.canvasElements
  }
})
