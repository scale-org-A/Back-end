// TODO:
// 최종 배포 시에 package.json에서
// "build": "tsc --noEmit false && vite build" ->  "build": "tsc -b && vite build",
// 꼭 바꿀 것

import ReactDOM from "react-dom/client";
import { RouterProvider } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import router from "@/routes";
import "@/styles/global.css";

const queryClient = new QueryClient();

ReactDOM.createRoot(document.getElementById("root")!).render(
	<QueryClientProvider client={queryClient}>
		<RouterProvider router={router} />
	</QueryClientProvider>,
);
