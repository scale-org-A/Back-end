import { BsPeopleFill } from "react-icons/bs";
import { Link } from "react-router";
import { Button } from "@/components/ui/button.tsx";
import { ChallengeParticipationProps } from "@/types/Challenge.ts";
import useAuthStore from "@/lib/store/authStore";
import useUserStore from "@/lib/store/userStore";

export default function ChallengeParticipation({
	participantCount,
	challengeDetailData,
}: ChallengeParticipationProps) {
	const { token } = useAuthStore();
	const { user } = useUserStore();
	return (
		<div className="flex flex-col gap-3 justify-center">
			<div className="flex gap-2 text-center font-semibold text-[15px] text-[#9B9B9B] items-center justify-center">
				<BsPeopleFill />
				{participantCount.toLocaleString()} 명 참가 중
			</div>
			<div className="flex gap-5 text-center font-bold text-[15px] items-center justify-center">
				<Button
					asChild
					className="w-[130px] h-[40px] text-white bg-[#14B8CF] border-[1.5px] items-center justify-center cursor-pointer dark:bg-[#0288a6]"
				>
					<Link to="upload" state={{ challengeDetailData }}>
						참여하기
					</Link>
				</Button>
				{token && user && (
					<Button
						asChild
						className="w-[130px] h-[40px] text-black bg-white border-[1.5px] items-center justify-center cursor-pointer dark:bg-gray-200 dark:text-gray-700"
					>
						<Link to="records/12">내 기록 확인하기</Link>
					</Button>
				)}
			</div>
		</div>
	);
}
