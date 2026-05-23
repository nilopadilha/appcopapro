import express from 'express';
import { createServer } from 'http';
import { Server } from 'socket.io';
import { createClient } from 'redis';
import { createAdapter } from '@socket.io/redis-adapter';
import amqp from 'amqplib';

const app = express();
const httpServer = createServer(app);

const io = new Server(httpServer, {
    cors: {
        origin: '*',
    },
});

const pubClient = createClient({ url: process.env.REDIS_URL || 'redis://localhost:6379' });
const subClient = pubClient.duplicate();

const RABBITMQ_URL = process.env.RABBITMQ_URL || 'amqp://guest:guest@localhost:5672';
let channel: amqp.Channel;

async function bootstrap() {
    await Promise.all([pubClient.connect(), subClient.connect()]);
    io.adapter(createAdapter(pubClient, subClient));

    const connection = await amqp.connect(RABBITMQ_URL);
    channel = await connection.createChannel();
    await channel.assertQueue('trocas_concluidas_queue', { durable: true });

    io.on('connection', (socket) => {
        console.log(`User connected: ${socket.id}`);

        socket.on('propor_troca', (data) => {
            // Lógica de matchmaking / emitir para sala de trocas
            console.log('Proposta recebida', data);
            socket.broadcast.emit('nova_proposta', data);
        });

        socket.on('aceitar_troca', (data) => {
            console.log('Troca aceita', data);
            // Publica no RabbitMQ para o Java processar de forma atômica
            const evento = {
                propostaId: data.propostaId,
                usuarioAceitouId: data.usuarioId,
                timestamp: new Date().toISOString()
            };
            
            channel.sendToQueue(
                'trocas_concluidas_queue', 
                Buffer.from(JSON.stringify(evento)), 
                { persistent: true }
            );

            // Notifica os usuários na sala que a troca está em processamento
            io.emit('troca_processando', { propostaId: data.propostaId });
        });

        socket.on('disconnect', () => {
            console.log(`User disconnected: ${socket.id}`);
        });
    });

    httpServer.listen(3000, () => {
        console.log('Trading Service running on port 3000');
    });
}

bootstrap().catch(console.error);
