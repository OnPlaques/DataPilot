import './globals.css';
import Sidebar from '../components/Sidebar';

export const metadata = {
    title: 'DataPilot Dashboard',
    description: 'Advanced Android Device Management Platform',
};

export default function RootLayout({ children }) {
    return (
        <html lang="en">
            <body className="flex h-screen bg-slate-900 text-slate-50 overflow-hidden">
                <Sidebar />
                <main className="flex-1 overflow-y-auto p-8 border-l border-slate-800">
                    {children}
                </main>
            </body>
        </html>
    );
}
