import { Outlet, ScrollRestoration, useLocation } from "react-router-dom";
import { Header } from "@/components/Header";
import { ThemeProvider } from "@/components/theme-provider";
import Toaster from "@/components/ui/toaster";
import {GlobalNotification} from "@/components/Notification";

export default function MainLayout() {
	const location = useLocation();
	return (
		<ThemeProvider defaultTheme="light" storageKey="vite-ui-theme">
			<div className="max-w-[600px] min-h-screen bg-white dark:bg-gray-800 mx-auto shadow-custom">
				<ScrollRestoration key={location.pathname} />
				<Header />
				<Outlet />
				<Toaster />
				<GlobalNotification />
			</div>
		</ThemeProvider>
	);
}
