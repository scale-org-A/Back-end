import { Link } from "react-router";
import notfound from "@/assets/images/404.png";
import { HeaderTop } from "@/components/Header";
import { Button } from "@/components/ui/button";

export default function NotFound404() {
	const shouldShowBottom = false;
	const shouldShowBottomComment = true;
	const shouldShowBottomChallenge = true;
	return (
		<div className="max-w-[600px] min-h-screen bg-white dark:bg-gray-800 mx-auto shadow-custom">
			<HeaderTop
				shouldShowBottom={shouldShowBottom}
				shouldShowBottomComment={shouldShowBottomComment}
				shouldShowBottomChilenge={shouldShowBottomChallenge}
			/>
			<div className="flex flex-col items-center mt-80">
				<img src={notfound} className="w-[200px] h-[200px]" alt="404" />

				<p
					className="text-base font-bold
			"
				>
					죄송합니다. 존재하지 않는 페이지입니다.
				</p>
				<div className="mt-5 w-full text-center">
					<Link to="/home">
						<Button>홈으로</Button>
					</Link>
				</div>
			</div>
		</div>
	);
}
