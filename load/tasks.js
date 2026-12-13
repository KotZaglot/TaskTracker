import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    deadlines: {
      executor: 'constant-arrival-rate', rate: 50, timeUnit: '1s',
      duration: __ENV.DURATION || '30s', preAllocatedVUs: 12, maxVUs: 40
    }
  },
  summaryTrendStats: ['avg', 'min', 'med', 'p(95)', 'p(99)', 'max'],
  thresholds: {
    http_req_duration: ['p(95)<50'], http_req_failed: ['rate<0.01'],
    checks: ['rate==1'], dropped_iterations: ['count==0']
  }
};

export default function () {
  const res = http.get(__ENV.BASE_URL + '/api/tasks?limit=50');
  check(res, {
    'first 50 in deadline order': r => {
      if (r.status !== 200) return false;
      const tasks = r.json();
      return tasks.length === 50 && tasks.every((t, i) => !i ||
        t.dueDate > tasks[i-1].dueDate ||
        (t.dueDate === tasks[i-1].dueDate && t.id > tasks[i-1].id));
    }
  });
}
