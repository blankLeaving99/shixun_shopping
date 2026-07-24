import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { RouteLocationNormalized } from 'vue-router'

export const useTagsViewStore = defineStore('tagsView', () => {
  const visitedViews = ref<RouteLocationNormalized[]>([])
  const cachedViews = ref<string[]>([])

  const addView = (view: RouteLocationNormalized) => {
    if (visitedViews.value.some(v => v.path === view.path)) return
    visitedViews.value.push(Object.assign({}, view))
    if (view.name && view.meta?.keepAlive) {
      cachedViews.value.push(view.name as string)
    }
  }

  const addVisitedView = (view: RouteLocationNormalized) => {
    if (visitedViews.value.some(v => v.path === view.path)) return
    visitedViews.value.push(Object.assign({}, view))
  }

  const delView = (view: RouteLocationNormalized) => {
    return new Promise<void>((resolve) => {
      const idx = visitedViews.value.findIndex(v => v.path === view.path)
      if (idx !== -1) visitedViews.value.splice(idx, 1)
      if (view.name) {
        const cacheIdx = cachedViews.value.indexOf(view.name as string)
        if (cacheIdx !== -1) cachedViews.value.splice(cacheIdx, 1)
      }
      resolve()
    })
  }

  const delOthersViews = (view: RouteLocationNormalized) => {
    visitedViews.value = visitedViews.value.filter(v => v.path === view.path)
  }

  const delAllViews = () => {
    visitedViews.value = []
    cachedViews.value = []
  }

  return { visitedViews, cachedViews, addView, addVisitedView, delView, delOthersViews, delAllViews }
})
