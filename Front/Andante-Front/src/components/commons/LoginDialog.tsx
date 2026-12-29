import { useNavigate } from "react-router-dom";
import {
	Dialog,
	DialogContent,
	DialogHeader,
	DialogTitle,
	DialogDescription,
	DialogFooter,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";

export default function LoginDialog({ onClose }: { onClose: () => void }) {
	const navigate = useNavigate();

	const handleLogin = () => {
		navigate("/auth/login");
		onClose?.();
	};

	return (
		<Dialog open onOpenChange={onClose}>
			<DialogContent className="sm:max-w-[425px]">
				<DialogHeader>
					<DialogTitle>로그인이 필요합니다</DialogTitle>
					<DialogDescription>
						피드를 확인하려면 로그인이 필요합니다.
					</DialogDescription>
				</DialogHeader>
				<DialogFooter>
					<Button onClick={handleLogin}>로그인하기</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
