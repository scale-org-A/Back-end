import {useEffect} from "react";
import {useToast} from "@/hooks/use-toast.ts";
import {LevelUpNotificationProps} from "@/types/User.ts";

export default function LevelUpNotification(props: LevelUpNotificationProps) {
    const {toast} = useToast();
    // eslint-disable-next-line react/destructuring-assignment
    const levelUp = 'levelUp' in props ? props.levelUp : props;
    // eslint-disable-next-line react/destructuring-assignment
    const onClose = 'onClose' in props ? props.onClose : () => {};

    useEffect(() => {
        if (levelUp) {
            toast({
                title: (
                    <div className="text-sm font-bold flex items-center justify-center gap-2">
                        <span className="animate-[spin_2s_linear_infinite]">✨</span>
                        <span className="bg-gradient-to-r from-yellow-300 via-yellow-400 to-yellow-300 text-transparent bg-clip-text animate-gradient bg-300% font-extrabold">
                            LEVEL UP!
                        </span>
                        <span className="animate-[spin_2s_linear_infinite]">✨</span>
                    </div>
                ),
                description: (
                    <div className="space-y-4 text-white w-full">
                        <div className="text-sm font-semibold bg-black/20 p-4 rounded-lg">
                            <div className="flex justify-between items-center mb-3">
                                <span className="flex items-center gap-2">
                                    <span className="animate-pulse">⭐</span>
                                    레벨
                                </span>
                                <span className="text-yellow-300 text-xl font-bold animate-bounce">
                                    Lv.{levelUp.level}
                                </span>
                            </div>
                            <p className="text-xs text-center text-gray-200 animate-pulse mt-2">
                                더 높은 레벨을 향해 계속 도전해보세요!
                            </p>
                        </div>
                    </div>
                ),
                duration: 3000,
                className: "bg-gradient-to-r from-[#14B8CF] to-[#0288A7] border-none shadow-lg shadow-cyan-500/50 animate-appear",
            });
        }

        // 토스트 메시지가 표시된 후 onClose 호출
        const timer = setTimeout(() => {
            onClose();
        }, 3000);

        return () => clearTimeout(timer);
    }, [levelUp, toast, onClose]);

    return null; // 토스트 메시지만 표시하므로 null 반환
}