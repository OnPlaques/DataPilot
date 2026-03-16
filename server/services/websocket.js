const { Server } = require('socket.io');

let io;

const initWebSocket = (server) => {
    io = new Server(server, {
        cors: {
            origin: "*", // Adjust for production
            methods: ["GET", "POST"]
        }
    });

    io.on('connection', (socket) => {
        console.log(`New connection: ${socket.id}`);

        // Auth middleware placeholder - verify deviceToken or user JWT
        const token = socket.handshake.query.token;
        if (!token) {
            console.log("Disconnecting - No token provided");
            socket.disconnect();
            return;
        }

        // Devices emit this on connect
        socket.on('register_device', (data) => {
            console.log(`Device registered on socket: ${data.deviceId}`);
            socket.join(data.deviceId); // Room for specific device
        });

        // Laptop dashboard emits this to send a command to a phone
        socket.on('dispatch_command', (data) => {
            // data: { deviceId: '123', command: 'capture_screenshot' }
            console.log(`Dispatching command ${data.command} to device ${data.deviceId}`);
            io.to(data.deviceId).emit('device_command', {
                command: data.command,
                timestamp: Date.now()
            });
        });

        // Devices emit this when sending real-time logs (e.g. new SMS)
        socket.on('device_event', (eventData) => {
            // Forward to dashboards listening to this user/device
            const { deviceId, type, payload } = eventData;
            io.emit(`dashboard_update_${deviceId}`, eventData); // Broadcast to UI
        });

        socket.on('disconnect', () => {
            console.log(`Client disconnected: ${socket.id}`);
        });
    });
};

const getIO = () => {
    if (!io) throw new Error("Socket.io not initialized");
    return io;
}

module.exports = { initWebSocket, getIO };
