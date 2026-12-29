import { useEffect, useState } from "react";
import {
	Dialog,
	DialogContent,
	DialogHeader,
	DialogTitle,
	DialogDescription,
	DialogFooter,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";

export interface FeedEditDialogProps {
	isOpen: boolean;
	onCancel: () => void;
	onConfirm: (newContent: string, newIsVisible: boolean) => void;
	currentContent: string;
	currentIsVisible: boolean;
}

export default function FeedEditDialog({
	isOpen,
	onCancel,
	onConfirm,
	currentContent,
	currentIsVisible,
}: FeedEditDialogProps) {
	const [content, setContent] = useState<string>(currentContent);
	const [isVisible, setIsVisible] = useState<boolean>(currentIsVisible);

	// 부모의 값이 변경되면 내부 상태를 업데이트
	useEffect(() => {
		setContent(currentContent);
	}, [currentContent]);

	useEffect(() => {
		setIsVisible(currentIsVisible);
	}, [currentIsVisible]);

	const handleConfirm = () => {
		onConfirm(content, isVisible);
	};

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(open) => {
				if (!open) onCancel();
			}}
		>
			<DialogContent className="sm:max-w-[425px] dark:bg-gray-800">
				<DialogHeader>
					<DialogTitle>피드 수정</DialogTitle>
					<DialogDescription>
						피드 내용을 수정하고 공개 여부를 선택할 수 있습니다.
					</DialogDescription>
				</DialogHeader>
				<div className="my-4">
					<textarea
						value={content}
						onChange={(e) => setContent(e.target.value)}
						placeholder="피드 내용을 수정하세요"
						maxLength={200}
						className={`w-full p-2 border rounded-md resize-none dark:bg-gray-700 dark:text-gray-300 ${
							content.length === 200 ? "border-red-500" : "border-gray-300"
						}`}
						rows={4}
					/>
					<div className="text-right text-xs text-gray-500 mt-1">
						{content.length} / 200
					</div>
				</div>
				<div className="my-4">
					<p className="mb-2 text-sm font-medium">게시글 공개 여부</p>
					<RadioGroup
						value={isVisible ? "public" : "private"}
						onValueChange={(value) => setIsVisible(value === "public")}
						className="flex space-x-4"
					>
						<div className="flex items-center space-x-2">
							<RadioGroupItem value="public" id="public" />
							<label htmlFor="public" className="text-sm">
								공개
							</label>
						</div>
						<div className="flex items-center space-x-2">
							<RadioGroupItem value="private" id="private" />
							<label htmlFor="private" className="text-sm">
								비공개
							</label>
						</div>
					</RadioGroup>
				</div>
				<DialogFooter>
					<Button variant="outline" onClick={onCancel}>
						취소
					</Button>
					<Button onClick={handleConfirm}>저장</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
