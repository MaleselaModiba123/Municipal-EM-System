import useResource from './useResource.js'
import { dashboardPath } from '../services/ResidentService.js'

export default function useDashboard(startDate, endDate) {
  return useResource(dashboardPath(startDate, endDate), { keepPreviousData: true })
}
