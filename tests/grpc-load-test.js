import grpc from 'k6/net/grpc';
import { check, sleep } from 'k6';

const client = new grpc.Client();
const client_proto = '../src/main/proto/hotel.proto'; // Assuming path

export const options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '30s', target: 100 },
        { duration: '30s', target: 0 },
    ],
};

export default () => {
    client.connect('localhost:9090', {
        plaintext: true
    });

    const data = { id: 1 };
    const response = client.invoke('hotel.HotelService/GetReservation', data);

    check(response, {
        'status is OK': (r) => r && r.status === grpc.StatusOK,
    });

    client.close();
    sleep(1);
};
