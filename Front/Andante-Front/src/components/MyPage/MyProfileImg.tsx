import { MyProfileImgProps } from "@/types/MyPage";

export default function MyProfileImg({ img }: MyProfileImgProps) {
	return (
		<section>
			<img
				alt="프로필이미지"
				src={`${img}`}
				className="w-32 h-32 rounded-full"
			/>
		</section>
	);
}
