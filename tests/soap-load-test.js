import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '30s', target: 100 },
        { duration: '30s', target: 0 },
    ],
};

const BASE_URL = 'http://localhost:8080/ws';

export default function () {
    const soapEnvelope = `
    <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:soap="http://hotel.com/soap">
       <soapenv:Header/>
       <soapenv:Body>
          <soap:getReservationByIdRequest>
             <soap:id>1</soap:id>
          </soap:getReservationByIdRequest>
       </soapenv:Body>
    </soapenv:Envelope>
  `;

    const headers = {
        'Content-Type': 'text/xml',
    };

    const res = http.post(BASE_URL, soapEnvelope, { headers: headers });

    check(res, {
        'status is 200': (r) => r.status === 200,
    });

    sleep(1);
}
