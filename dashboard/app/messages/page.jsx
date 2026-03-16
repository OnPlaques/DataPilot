export default function MessagesPage() {
    return (
        <div className="h-full flex flex-col">
            <header className="mb-8">
                <h2 className="text-3xl font-bold text-white tracking-tight">SMS Messages</h2>
                <p className="text-slate-400 mt-1">View incoming and outgoing texts.</p>
            </header>

            <div className="flex-1 glass-panel rounded-2xl p-6 flex flex-col">
                <div className="grid grid-cols-1 md:grid-cols-3 gap-6 h-full">
                    {/* Contacts Sidebar */}
                    <div className="col-span-1 border-r border-slate-700/50 pr-6 space-y-4 overflow-y-auto">
                        <h3 className="font-medium text-slate-300 mb-4 tracking-wide text-sm uppercase">Recent Conversations</h3>
                        <div className="text-sm text-slate-500 italic">No messages synced yet.</div>
                    </div>

                    {/* Active Chat Viewer */}
                    <div className="col-span-2 flex flex-col justify-center items-center text-slate-500">
                        Select a conversation to view messages.
                    </div>
                </div>
            </div>
        </div>
    );
}
