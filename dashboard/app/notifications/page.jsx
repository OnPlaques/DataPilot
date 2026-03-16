export default function NotificationsPage() {
    return (
        <div className="h-full flex flex-col">
            <header className="mb-8">
                <h2 className="text-3xl font-bold text-white tracking-tight">Notifications</h2>
                <p className="text-slate-400 mt-1">Real-time alerts syncing from your device.</p>
            </header>

            <div className="flex-1 glass-panel rounded-2xl p-6">
                <div className="flex items-center justify-between mb-6">
                    <h3 className="text-xl font-semibold text-white">Recent Alerts</h3>
                    <button className="text-sm bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded-lg font-medium transition-colors">
                        Clear All
                    </button>
                </div>

                <div className="space-y-4">
                    {/* Placeholder for Notifications List */}
                    <div className="text-slate-500 flex items-center justify-center p-8 bg-slate-800/50 rounded-xl border border-dashed border-slate-700">
                        Waiting for notifications...
                    </div>
                </div>
            </div>
        </div>
    );
}
