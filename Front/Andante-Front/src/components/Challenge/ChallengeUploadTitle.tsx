import { ChallengeUploadTitleProps } from "@/types/Challenge";
import { CardTitle } from "../ui/card";

export default function ChallengeUploadTitle({
	boldText,
	text,
}: ChallengeUploadTitleProps) {
	return (
		<CardTitle className="text-[24px] font-bold flex items-center gap-1 dark:text-gray-300">
			<span className="text-2xl">#</span>
			<span className="text-[#14B8CF]">{boldText}</span>
			{text}
		</CardTitle>
	);
}
