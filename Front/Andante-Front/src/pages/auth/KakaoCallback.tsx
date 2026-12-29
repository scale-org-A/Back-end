import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { kakaoLoginAPI } from "@/api/auth";
import { OauthLoginResponse } from "@/types/auth";
import { getUserProfileAPI } from "@/api/user";
import useAuthStore from "@/lib/store/authStore";
import useUserStore from "@/lib/store/userStore";
import { UserHeaderAPIResponse } from "@/types/MyPage";
import { useToast } from "@/hooks/use-toast";
import Spinner from "@/components/ui/spinner";
import useNotificationStore from "@/lib/store/notificationStore.ts";

export default function KakaoCallback() {
	const navigate = useNavigate();
	const { setToken } = useAuthStore();
	const { setUser } = useUserStore();
	const { toast } = useToast();
	const { addMultipleNotifications } = useNotificationStore();

	useEffect(() => {
		const handleKakaoLogin = async () => {
			const query = new URLSearchParams(window.location.search);
			const code = query.get("code");

			if (!code) {
				toast({
					title: "카카오 인증 실패",
					description: "카카오 인증 코드를 받아올 수 없습니다.",
					variant: "destructive",
				});
				navigate("/login");
				return;
			}

			try {
				// 1. 카카오 로그인 API 호출 (비동기 처리)
				const kakaoLoginResponse: OauthLoginResponse = await kakaoLoginAPI(
					code,
				);

				// 2. 로그인 성공 시 토큰 저장 및 리다이렉트
				setToken(kakaoLoginResponse.jwtToken);

				const userProfile: UserHeaderAPIResponse = await getUserProfileAPI();

				// zustand 스토어에 저장
				setUser(userProfile);

				// 뱃지 알림 추가 (토스트 메시지보다 먼저)
				if (kakaoLoginResponse?.badges && kakaoLoginResponse.badges.length > 0) {
					const badgeNotifications = kakaoLoginResponse.badges.map(badge => ({
						type: 'badge' as const,
						data: badge
					}));
					addMultipleNotifications(badgeNotifications);
				}

				// 신규 회원 체크
				if (kakaoLoginResponse.newUser) {
					navigate("/auth/signup");
					return; // 신규 회원인 경우 여기서 종료
				}

				// 로그인 성공 토스트 및 홈 이동
				toast({
					title: "카카오 로그인 성공",
					description: "카카오 로그인에 성공하셨습니다.",
					variant: "success",
				});
				navigate("/home");
			} catch (error) {
				navigate("/login");
				toast({
					title: "카카오 로그인 실패",
					description:
						error instanceof Error
							? error.message
							: "카카오 로그인에 실패하셨습니다.",
					variant: "destructive",
				});
			}
		};

		handleKakaoLogin();
	}, [navigate, setToken, setUser, toast]);

	return (
		<div className="flex justify-center items-center flex-col mt-40 gap-5">
			<Spinner size="large" />
			<span className="text-2xl font-bold">카카오 로그인 처리 중...</span>
		</div>
	);
}
