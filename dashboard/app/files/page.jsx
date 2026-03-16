export default function FilesPage() {
    return (
        <div className="h-full flex flex-col">
            <header className="mb-8">
                <h2 className="text-3xl font-bold text-white tracking-tight">Device Files</h2>
                <p className="text-slate-400 mt-1">Browse and download files remotely.</p>
            </header>

            <div className="flex-1 glass-panel rounded-2xl p-6">
                <div className="flex items-center space-x-4 mb-6 pb-6 border-b border-slate-700/50">
                    <button className="text-sm bg-slate-700 hover:bg-slate-600 px-4 py-2 rounded-lg transition-colors font-medium">Up One Level</button>
                    <div className="text-sm text-slate-400 font-mono flex-1 bg-slate-800 p-2 rounded-lg">/storage/emulated/0/</div>
                    <button className="text-sm bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded-lg transition-colors font-medium">Refresh</button>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
                    {/* Placeholder Files */}
                    <div className="text-sm text-slate-500 italic p-4">Directory is empty or undiscovered.</div>
                </div>
            </div>
        </div>
    );
}
