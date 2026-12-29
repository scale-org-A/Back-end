import { useState, ChangeEvent } from "react";
import {
	Dialog,
	DialogContent,
	DialogHeader,
	DialogTitle,
	DialogDescription,
	DialogFooter,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { ProfileChangeDialogProps } from "@/types/MyPage";

export default function ProfileChangeDialog({
	isOpen,
	onCancel,
	onConfirm,
	currentNickname,
	currentImgUrl,
}: ProfileChangeDialogProps) {
	const [nickname, setNickname] = useState<string>(currentNickname);
	const [imgFile, setImgFile] = useState<File | null>(null);
	const [imagePreviewUrl, setImagePreviewUrl] = useState<string>(currentImgUrl);

	const maxNicknameLength = 8; // 닉네임 최대 길이를 20글자로 제한

	const handleImageChange = (e: ChangeEvent<HTMLInputElement>) => {
		const file = e.target.files?.[0];
		if (file) {
			setImgFile(file);
			const reader = new FileReader();
			reader.onloadend = () => {
				setImagePreviewUrl(reader.result as string);
			};
			reader.readAsDataURL(file);
		}
	};

	const handleConfirm = () => {
		// onConfirm에 File 객체를 전달 (파일이 없으면 null 전달)
		onConfirm(nickname, imgFile);
	};

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(open) => {
				if (!open) onCancel();
			}}
		>
			<DialogContent className="sm:max-w-[425px]">
				<DialogHeader>
					<DialogTitle>프로필 수정</DialogTitle>
					<DialogDescription>
						닉네임과 프로필 이미지를 변경할 수 있습니다.
					</DialogDescription>
				</DialogHeader>
				<div className="space-y-4 my-4">
					<div>
						<Label
							htmlFor="nickname"
							className="block text-sm font-medium text-gray-700"
						>
							닉네임
							<Input
								id="nickname"
								value={nickname}
								onChange={(e) => setNickname(e.target.value)}
								placeholder="새 닉네임 입력"
								className={`mt-1 ${
									nickname.length === maxNicknameLength
										? "border-red-500"
										: "border-gray-300"
								}`}
								maxLength={maxNicknameLength}
							/>
						</Label>
						<div className="text-right text-xs text-gray-500 mt-1">
							{nickname.length} / {maxNicknameLength}
						</div>
					</div>
					<div className="grid gap-4 my-4">
						<section className="flex items-center">
							<Label
								htmlFor="profile-image"
								className="block text-sm font-medium text-gray-700"
							>
								프로필 이미지
								<Input
									id="profile-image"
									type="file"
									accept="image/png, image/jpeg"
									onChange={handleImageChange}
									className="border mt-1 p-2 rounded-md"
								/>
							</Label>
						</section>
						<div>
							{imagePreviewUrl && (
								<div className="mt-2 flex justify-center">
									<img
										src={imagePreviewUrl}
										alt="Profile Preview"
										className="w-24 h-24 object-cover rounded-full border"
									/>
								</div>
							)}
						</div>
					</div>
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
