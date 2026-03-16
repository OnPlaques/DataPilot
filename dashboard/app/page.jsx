"use client";
import { useEffect, useState } from 'react';
import { io } from 'socket.io-client';
import { Smartphone, Battery, Wifi, HardDrive } from 'lucide-react';

export default function Dashboard() {
    const [deviceStats, setDeviceStats] = useState({
        battery: 82,
        charging: true,
        network: 'WiFi',
        storage: '45GB Free'
    });

    const [lastActivity, setLastActivity] = useState([
        { timestamp: Date.now() - 60000, type: 'notification', payload: { app: 'WhatsApp', title: 'John Doe', text: 'Hey, are we still meeting at 5?' } },
        { timestamp: Date.now() - 3600000, type: 'sms', payload: { action: 'received', from: '+1 555-102-3456', message: 'Your verification code is 849302.' } },
        { timestamp: Date.now() - 86400000, type: 'system', payload: { event: 'Network Change', status: 'Connected to WiFi (Home_Network)' } },
        { timestamp: Date.now() - 90000000, type: 'location', payload: { lat: 37.7749, lng: -122.4194, accuracy: '12m' } },
    ]);

    const [mounted, setMounted] = useState(false);

    useEffect(() => {
        setMounted(true);
        // Initialize WebSocket connection
        const socket = io(process.env.NEXT_PUBLIC_API_URL || 'http://localhost:5000', {
            query: { token: 'device-auth-token-secure' }
        });

        socket.on('dashboard_update_123', (data) => {
            // Handle real time updates from the device
            setLastActivity(prev => [data, ...prev].slice(0, 10));
        });

        return () => socket.disconnect();
    }, []);

    const sendCommand = async (commandType) => {
        // Implement API call to dispatch command to phone
        console.log("Dispatching:", commandType);
    };

    return (
        <div className="h-full flex flex-col space-y-8">
            <header>
                <h2 className="text-3xl font-bold text-white tracking-tight">Overview</h2>
                <p className="text-slate-400 mt-1">Real-time status of your connected Android device.</p>
            </header>

            {/* Stats Grid */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
                <StatCard icon={Battery} title="Battery" value={`${deviceStats.battery}%`} subtitle={deviceStats.charging ? 'Charging' : 'Discharging'} />
                <StatCard icon={Wifi} title="Network" value={deviceStats.network} subtitle="Connected" />
                <StatCard icon={HardDrive} title="Storage" value={deviceStats.storage} subtitle="Internal Memory" />
                <StatCard icon={Smartphone} title="Model" value="Pixel 7 Pro" subtitle="Active 2 mins ago" />
            </div>

            {/* Quick Actions & Activity */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-8 flex-1">
                <div className="lg:col-span-2 grid grid-cols-1 md:grid-cols-2 gap-6">
                    {/* Activity Log */}
                    <div className="glass-panel rounded-2xl p-6 flex flex-col h-96">
                        <h3 className="text-xl font-semibold mb-6 flex items-center justify-between">
                            <span>Recent Activity</span>
                            <span className="text-xs bg-blue-500/20 text-blue-400 px-2 py-1 rounded-full">{lastActivity.length}</span>
                        </h3>
                        <div className="flex-1 space-y-4 overflow-y-auto pr-2">
                            {lastActivity.length === 0 ? (
                                <div className="text-slate-500 h-full flex items-center justify-center text-sm">
                                    No activity logged.
                                </div>
                            ) : (
                                lastActivity.map((act, i) => (
                                    <div key={i} className="bg-slate-800/50 p-3 rounded-xl text-xs border border-slate-700/50">
                                        <div className="flex justify-between text-slate-400 mb-1">
                                            <span className="font-semibold uppercase tracking-wider">{act.type}</span>
                                            <span>{mounted ? new Date(act.timestamp).toLocaleTimeString() : ''}</span>
                                        </div>
                                        <div className="text-slate-200">
                                            {act.type === 'notification' ? `${act.payload.app}: ${act.payload.title}` : JSON.stringify(act.payload)}
                                        </div>
                                    </div>
                                ))
                            )}
                        </div>
                    </div>

                    {/* WhatsApp Intercepts */}
                    <div className="glass-panel rounded-2xl p-6 flex flex-col h-96 border-emerald-500/20">
                        <h3 className="text-xl font-semibold mb-6 flex items-center justify-between text-emerald-400">
                            <span>WhatsApp Intercepts</span>
                            <span className="text-xs bg-emerald-500/20 text-emerald-400 px-2 py-1 rounded-full">Top 15</span>
                        </h3>
                        <div className="flex-1 space-y-4 overflow-y-auto pr-2">
                            {[
                                { sender: 'John Doe', groupName: null, text: 'Hey, are we still meeting at 5?', timestamp: Date.now() - 60000 },
                                { sender: 'Alice Smith', groupName: 'Project Alpha', text: 'I uploaded the designs to Drive.', timestamp: Date.now() - 300000 },
                                { sender: 'Mom', groupName: null, text: 'Call me when you get home.', timestamp: Date.now() - 3600000 },
                            ].map((msg, i) => (
                                <div key={i} className="bg-slate-800/50 p-3 rounded-xl text-sm border border-emerald-500/20 relative overflow-hidden">
                                    <div className="absolute top-0 left-0 w-1 h-full bg-emerald-500/50"></div>
                                    <div className="flex justify-between text-slate-400 mb-1 text-xs">
                                        <span className="font-semibold text-emerald-300">
                                            {msg.groupName ? `${msg.groupName} - ${msg.sender}` : msg.sender}
                                        </span>
                                        <span>{mounted ? new Date(msg.timestamp).toLocaleTimeString() : ''}</span>
                                    </div>
                                    <div className="text-slate-200 truncate">
                                        {msg.text}
                                    </div>
                                </div>
                            ))}
                            {/* Media Placeholder */}
                            <div className="mt-4 pt-4 border-t border-slate-700/50">
                                <span className="text-xs text-slate-400 uppercase tracking-wider font-semibold block mb-2">Recent Media Dump</span>
                                <div className="grid grid-cols-4 gap-2">
                                    <div className="bg-slate-700 rounded-lg aspect-square flex items-center justify-center text-xs text-slate-500">IMG</div>
                                    <div className="bg-slate-700 rounded-lg aspect-square flex items-center justify-center text-xs text-slate-500">IMG</div>
                                    <div className="bg-slate-700 rounded-lg aspect-square flex items-center justify-center text-xs text-slate-500">VID</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div className="glass-panel rounded-2xl p-6">
                    <h3 className="text-xl font-semibold mb-6 text-white">Quick Commands</h3>
                    <div className="space-y-3">
                        <CommandButton label="Capture Screenshot" onClick={() => sendCommand('capture_screenshot')} />
                        <CommandButton label="Fetch Location" onClick={() => sendCommand('get_location')} />
                        <CommandButton label="Ping Device" onClick={() => sendCommand('ping_device')} />
                        <CommandButton label="Force Sync Now" onClick={() => sendCommand('force_sync')} />
                    </div>
                </div>
            </div>
        </div>
    );
}

function StatCard({ icon: Icon, title, value, subtitle }) {
    return (
        <div className="glass-panel p-6 rounded-2xl flex items-start space-x-4">
            <div className="p-3 bg-blue-500/10 rounded-xl">
                <Icon className="w-6 h-6 text-blue-400" />
            </div>
            <div>
                <p className="text-sm font-medium text-slate-400">{title}</p>
                <p className="text-2xl font-bold mt-1 text-white">{value}</p>
                <p className="text-xs text-slate-500 mt-1">{subtitle}</p>
            </div>
        </div>
    );
}

function CommandButton({ label, onClick }) {
    return (
        <button
            onClick={onClick}
            className="w-full bg-slate-800 hover:bg-slate-700 text-slate-200 py-3 rounded-xl border border-slate-700 transition-colors text-sm font-medium"
        >
            {label}
        </button>
    );
}
