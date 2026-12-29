import { FaComment } from "react-icons/fa6";
import { Link } from "react-router-dom";
import { Button } from "@/components/ui/button";
import Naver from "@/assets/images/naver.svg";

export default function Login() {
	const KAKAO_CLIENT_ID = import.meta.env.VITE_KAKAO_CLIENT_ID;
	const KAKAO_REDIRECT_URI = import.meta.env.VITE_KAKAO_REDIRECT_URI;
	const NAVER_CLIENT_ID = import.meta.env.VITE_NAVER_CLIENT_ID;
	const NAVER_REDIRECT_URI = import.meta.env.VITE_NAVER_REDIRECT_URI;
	const NAVER_STATE = crypto.randomUUID();

	return (
		<div className="flex flex-col items-center px-5">
			<p className="text-2xl font-bold text-center my-20 dark:text-gray-200">
				일일 챌린지로
				<br />
				새로운 연습의 발견
			</p>
			<span className="inline-flex items-center gap-2 px-3 h-6 shadow-custom bg-white dark:bg-gray-300 rounded-[16px] text-[#666666] dark:text-gray-600 text-xs font-medium">
				<span>
					⚡ 3초만에 로그인하고{" "}
					<strong className="font-bold">챌린지로 연습하기</strong>
				</span>
			</span>

			<Button
				asChild
				className="w-full rounded-[8px] h-12 mt-3 bg-[#FEE500] hover:bg-[#FEE500] text-[#111111]"
			>
				<Link
					to={`https://kauth.kakao.com/oauth/authorize?client_id=${KAKAO_CLIENT_ID}&response_type=code&redirect_uri=${KAKAO_REDIRECT_URI}`}
				>
					<FaComment className="mr-0.5" />
					Kakao로 로그인
				</Link>
			</Button>

			<Button
				asChild
				className="w-full rounded-[8px] h-12 mt-3 bg-[#03C75A] hover:bg-[#03C75A] text-gray-100"
			>
				<Link
					to={`https://nid.naver.com/oauth2.0/authorize?response_type=code&client_id=${NAVER_CLIENT_ID}&redirect_uri=${NAVER_REDIRECT_URI}&state=${NAVER_STATE}`}
				>
					<img src={Naver} alt="Naver Logo" className="mr-0.5 h-5" />
					Naver로 로그인
				</Link>
			</Button>
		</div>
	);
}
