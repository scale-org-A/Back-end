import { create } from "zustand";
import { getCookie, setCookie, deleteCookie } from "@/lib/utils/cookie";

interface AuthState {
	token: string | null;
	setToken: (token: string) => void;
	clearToken: () => void;
}

const useAuthStore = create<AuthState>((set) => ({
	token: getCookie("jwtToken"), // ✅ 페이지 새로고침 시 쿠키에서 토큰 불러오기
	setToken: (token) => {
		setCookie("jwtToken", token, 2); // ✅ 쿠키에 2시간 동안 토큰 저장
		set({ token });
	},
	clearToken: () => {
		deleteCookie("jwtToken"); // ✅ 쿠키에서 토큰 삭제
		set({ token: null });
	},
}));

export default useAuthStore;
