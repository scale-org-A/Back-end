import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { NaverLoginAPI } from "@/api/auth";
import { OauthLoginResponse } from "@/types/auth";
import { getUserProfileAPI } from "@/api/user";
import useAuthStore from "@/lib/store/authStore";
import useUserStore from "@/lib/store/userStore";
import { UserHeaderAPIResponse } from "@/types/MyPage";
import { useToast } from "@/hooks/use-toast";
import Spinner from "@/components/ui/spinner";
import useNotificationStore from "@/lib/store/notificationStore";

export default function NaverCallback() {
	const navigate = useNavigate();
	const { setToken } = useAuthStore();
	const { setUser } = useUserStore();
	const { toast } = useToast();
	const { addMultipleNotifications } = useNotificationStore();

	useEffect(() => {
		const handleNaverLogin = async () => {
			const query = new URLSearchParams(window.location.search);
			const code = query.get("code");
			const state = query.get("state");

			if (!code) {
				toast({
					title: "네이버 인증 실패",
					description: "네이버 인증 코드를 받아올 수 없습니다.",
					variant: "destructive",
				});
				navigate("/login");
				return;
			}

			if (!state) {
				toast({
					title: "네이버 인증 실패",
					description: "네이버 인증 상태를 받아올 수 없습니다.",
					variant: "destructive",
				});
				navigate("/login");
				return;
			}

			try {
				// 1. 네이버 로그인 API 호출 (비동기 처리)
				const NaverLoginResponse: OauthLoginResponse = await NaverLoginAPI({
					code,
					state,
				});

				// 2. 로그인 성공 시 토큰 저장 및 리다이렉트
				setToken(NaverLoginResponse.jwtToken);

				const userProfile: UserHeaderAPIResponse = await getUserProfileAPI();

				// zustand 스토어에 저장
				setUser(userProfile);

				// 뱃지 알림 추가
				if (NaverLoginResponse?.badges && NaverLoginResponse.badges.length > 0) {
					const badgeNotifications = NaverLoginResponse.badges.map(badge => ({
						type: 'badge' as const,
						data: badge
					}));
					addMultipleNotifications(badgeNotifications);
				}

				toast({
					title: "네이버 로그인 성공",
					description: "네이버 로그인에 성공하셨습니다.",
					variant: "success",
				});

				// 신규 회원이면 회원 가입 페이지로 이동
				if (NaverLoginResponse.newUser) {
					navigate("/auth/signup");
				} else {
					navigate("/home");
				}
			} catch (error) {
				navigate("/login");
				toast({
					title: "네이버 로그인 실패",
					description:
						error instanceof Error
							? error.message
							: "네이버 로그인에 실패하셨습니다.",
					variant: "destructive",
				});
			}
		};

		handleNaverLogin();
	}, [navigate, setToken, setUser, toast, addMultipleNotifications]);

	return (
		<div className="flex justify-center items-center flex-col mt-40 gap-5">
			<Spinner size="large" />
			<span className="text-2xl font-bold">네이버 로그인 처리 중...</span>
		</div>
	);
}
