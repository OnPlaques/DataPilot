const express = require('express');
const router = express.Router();
const crypto = require('crypto');
const Device = require('../models/Device');
const Activity = require('../models/Activity');
const { getIO } = require('../services/websocket');

// Middleware to mock verifying a device token (this could be JWT or static key)
const verifyDevice = async (req, res, next) => {
    const token = req.headers['authorization'];
    if (!token) return res.status(401).json({ error: 'Missing token' });
    const device = await Device.findOne({ deviceToken: token.replace('Bearer ', '') });
    if (!device) return res.status(403).json({ error: 'Invalid device' });
    req.device = device;
    next();
};

// POST /api/device/register -> Registers a phone and gives it a token
router.post('/register', async (req, res) => {
    try {
        const { userId, deviceId, deviceName } = req.body;

        let device = await Device.findOne({ deviceId });
        if (!device) {
            const deviceToken = crypto.randomBytes(32).toString('hex');
            device = new Device({ userId, deviceId, deviceName, deviceToken });
            await device.save();
        }
        res.json({ token: device.deviceToken });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// POST /api/device/upload -> The phone sends batched logs/activity here
router.post('/upload', verifyDevice, async (req, res) => {
    try {
        const { activities } = req.body; // Array of objects

        if (activities && activities.length > 0) {
            const docs = activities.map(a => ({
                deviceId: req.device.deviceId,
                type: a.type, // e.g., 'notification', 'sms', 'location'
                data: a.data,
                timestamp: a.timestamp || Date.now()
            }));
            await Activity.insertMany(docs);

            // Realtime push to dash
            const io = getIO();
            io.emit(`dashboard_update_${req.device.deviceId}`, { event: 'batch_upload', count: docs.length });
        }
        res.json({ success: true });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// GET /api/device/activity -> Dashboard fetches history
router.get('/activity', async (req, res) => {
    try {
        const { deviceId, type, limit = 50 } = req.query;
        const filter = { deviceId };
        if (type) filter.type = type;

        const activities = await Activity.find(filter)
            .sort({ timestamp: -1 })
            .limit(Number(limit));
        res.json(activities);
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

module.exports = router;
