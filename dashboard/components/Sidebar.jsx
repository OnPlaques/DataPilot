import Link from 'next/link';
import {
    Home,
    Smartphone,
    Bell,
    MessageSquare,
    Folder,
    MapPing
} from 'lucide-react';

export default function Sidebar() {
    const routes = [
        { name: 'Dashboard', path: '/', icon: Home },
        { name: 'Notifications', path: '/notifications', icon: Bell },
        { name: 'Messages', path: '/messages', icon: MessageSquare },
        { name: 'Files', path: '/files', icon: Folder },
        { name: 'Location Map', path: '/location', icon: MapPing },
        { name: 'Device Status', path: '/status', icon: Smartphone },
    ];

    return (
        <aside className="w-64 bg-slate-900 flex flex-col h-full">
            <div className="p-6">
                <h1 className="text-2xl font-bold bg-gradient-to-r from-blue-400 to-indigo-500 bg-clip-text text-transparent">
                    DataPilot
                </h1>
                <p className="text-sm text-slate-400 mt-1">Local Control Center</p>
            </div>

            <nav className="flex-1 px-4 space-y-2 mt-4">
                {routes.map((route) => {
                    const Icon = route.icon;
                    return (
                        <Link
                            key={route.path}
                            href={route.path}
                            className="flex items-center space-x-3 text-slate-300 hover:text-white hover:bg-slate-800 rounded-lg px-4 py-3 transition-colors duration-200"
                        >
                            {Icon && <Icon className="w-5 h-5" />}
                            <span className="font-medium">{route.name}</span>
                        </Link>
                    );
                })}
            </nav>

            <div className="p-4 border-t border-slate-800">
                <div className="flex items-center space-x-3">
                    <div className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></div>
                    <span className="text-sm text-slate-400">Server Connected</span>
                </div>
            </div>
        </aside>
    );
}
