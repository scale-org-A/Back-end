import { MyInfoProps } from "@/types/MyPage";

export default function MyInfo({ content, title }: MyInfoProps) {
	return (
		<section className="flex flex-col items-center justify-center text-center">
			<p className="font-semibold dark:text-gray-400">{content}</p>
			<p className="font-semibold text-sm text-[#9b9b9b] dark:text-gray-500">
				{title}
			</p>
		</section>
	);
}
