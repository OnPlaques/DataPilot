const mongoose = require('mongoose');

const DeviceSchema = new mongoose.Schema({
    userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    deviceId: { type: String, required: true, unique: true },
    deviceName: { type: String },
    deviceToken: { type: String, required: true },
    lastSeen: { type: Date, default: Date.now },
    status: {
        battery: Number,
        isCharging: Boolean,
        networkType: String
    },
    registeredAt: { type: Date, default: Date.now }
});

module.exports = mongoose.model('Device', DeviceSchema);
