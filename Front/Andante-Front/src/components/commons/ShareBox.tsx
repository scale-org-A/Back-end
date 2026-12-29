import { useState } from "react";
import { Loader2 } from "lucide-react";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group.tsx";
import { Label } from "@/components/ui/label.tsx";
import { Textarea } from "@/components/ui/textarea.tsx";
import { Button } from "@/components/ui/button.tsx";
import { Card } from "@/components/ui/card.tsx";
import { ShareBoxProps } from "@/types/commons/Upload.ts";

export default function ShareBox({ isChallenge, onShare }: ShareBoxProps) {
	const [content, setContent] = useState("");
	const [visibility, setVisibility] = useState(true);
	const [isLoading, setIsLoading] = useState(false);

	const handleShare = async () => {
		if (onShare) {
			setIsLoading(true);
			try {
				await onShare(content, visibility);
			} finally {
				setIsLoading(false);
			}
		}
	};

	return (
		<Card className="w-full bg-[#F7F7FA] p-5 space-y-6 dark:bg-gray-700 dark:text-gray-300">
			{/* 제목 */}
			{isChallenge && (
				<div className="text-center space-y-1 font-bold text-xl">
					<h2>
						<span className="text-[#14B8CF]">챌린지 결과</span>를 공유하면
					</h2>
					<p className="text-gray-900 dark:text-gray-200">
						추가 경험치를 받을 수 있어요
					</p>
				</div>
			)}
			{/* 공개 설정 */}
			<div className="space-y-3 dark:text-gray-300">
				<h3 className="font-semibold">공개 설정</h3>
				<RadioGroup
					defaultValue="public"
					className="flex gap-8"
					onValueChange={(value) => setVisibility(value === "public")}
				>
					<div className="flex items-center space-x-2">
						<RadioGroupItem value="public" id="public" />
						<Label htmlFor="public">공개</Label>
					</div>
					<div className="flex items-center space-x-2">
						<RadioGroupItem value="private" id="private" />
						<Label htmlFor="private">비공개</Label>
					</div>
				</RadioGroup>
			</div>
			{/* 내용 입력 */}
			<Textarea
				value={content}
				onChange={(e) => setContent(e.target.value)}
				maxLength={200}
				placeholder="공유하고 싶은 내용을 작성해주세요"
				className={`min-h-[150px] border-2 border-dashed ${
					content.length === 200 ? "border-red-500" : "border-gray-300"
				} bg-[#F7F7FA] resize-none dark:text-gray-700 dark:bg-gray-200`}
			/>
			<div className="text-right text-xs text-gray-500 mt-1">
				{content.length} / 200
			</div>
			<div className="flex flex-col items-center space-x-2">
				<Button
					onClick={handleShare}
					className="bg-white text-gray-900 hover:bg-gray-100 px-8 dark:bg-gray-200"
					disabled={isLoading}
				>
					{isLoading ? (
						<>
							<Loader2 className="mr-2 h-4 w-4 animate-spin" />
							공유 중...
						</>
					) : (
						"공유하기"
					)}
				</Button>
			</div>
		</Card>
	);
}
