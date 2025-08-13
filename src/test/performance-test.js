import http from 'k6/http';
import { check } from 'k6';

export const options = {
    vus: 200,
    duration: '1m',
    insecureSkipTLSVerify: true,
};

export default function () {
    const res = http.get("https://localhost:8443/product/getAll");

    check(res, {
        "status is 200": (r) => r.status === 200,
    });
}
