import { motion } from "framer-motion";
import ReactConfetti from 'react-confetti';
import { useEffect, useState } from 'react';
import { BadgeAcquisitionNotificationProps } from "@/types/Badge.ts";
import { Dialog, DialogContent, DialogTitle, DialogDescription } from "@/components/ui/dialog.tsx";
import { Button } from "@/components/ui/button.tsx";
import baseS3Url from "@/api/s3Uri-commons.ts";

export default function BadgeAcquisitionNotification(props: BadgeAcquisitionNotificationProps) {
    const [showConfetti, setShowConfetti] = useState(true);
    const [windowSize, setWindowSize] = useState({
        width: window.innerWidth,
        height: window.innerHeight,
    });

    useEffect(() => {
        const handleResize = () => {
            setWindowSize({
                width: window.innerWidth,
                height: window.innerHeight,
            });
        };

        window.addEventListener('resize', handleResize);
        
        const timer = setTimeout(() => {
            setShowConfetti(false);
        }, 5000);

        return () => {
            window.removeEventListener('resize', handleResize);
            clearTimeout(timer);
        };
    }, []);

    const badge = 'badge' in props ? props.badge : props;
    const onClose = 'onClose' in props ? props.onClose : () => {};

    if (!badge || !badge.title) {
        console.error('Invalid badge data:', badge);
        return null;
    }

    // 화면 중앙 위치 계산
    const centerX = windowSize.width / 2;
    const centerY = windowSize.height / 2;

    return (
        <>
            {showConfetti && (
                <ReactConfetti
                    style={{
                        position: 'fixed',
                        top: 0,
                        left: 0,
                        pointerEvents: 'none',
                        zIndex: 9999,
                    }}
                    numberOfPieces={200}
                    recycle={false}
                    colors={['#06b6d4', '#3b82f6', '#6366f1', '#8b5cf6']}
                    gravity={0.2}
                    confettiSource={{
                        x: centerX,
                        y: centerY - 200, // 모달 위쪽에서 시작
                        w: 100,
                        h: 0
                    }}
                    width={windowSize.width}
                    height={windowSize.height}
                    tweenDuration={1000}
                    initialVelocityY={10}
                />
            )}
            <Dialog open onOpenChange={() => onClose()}>
                <DialogContent className="badge-dialog-content sm:max-w-[425px] fixed top-[50%] left-[50%] -translate-x-[50%] -translate-y-[50%] 
                                    bg-white dark:bg-gray-800 rounded-lg shadow-[0_0_30px_rgba(20,184,207,0.3)] 
                                    animate-in fade-in-0 zoom-in-95 duration-300
                                    dark:shadow-[0_0_30px_rgba(20,184,207,0.2)]
                                    hover:shadow-[0_0_50px_rgba(20,184,207,0.4)]
                                    transition-shadow duration-500">
                    {/* 접근성을 위한 타이틀 */}
                    <DialogTitle className="sr-only">
                        새로운 뱃지 획득
                    </DialogTitle>

                    {/* 접근성을 위한 설명 */}
                    <DialogDescription className="sr-only">
                        {badge.title} 뱃지를 획득했습니다. {badge.description}
                    </DialogDescription>

                    <motion.div
                        className="flex flex-col items-center gap-4 p-6"
                        initial={{ opacity: 0, scale: 0.9 }}
                        animate={{ opacity: 1, scale: 1 }}
                        transition={{
                            duration: 0.3,
                            ease: "easeOut"
                        }}
                    >
                        <motion.img
                            src={`${baseS3Url}/system/badge/${badge.badgeId}.jpg`}
                            alt={badge.title}
                            className="w-24 h-24 object-contain animate-pulse"
                            initial={{ rotate: -180, scale: 0 }}
                            animate={{ rotate: 0, scale: 1 }}
                            transition={{
                                duration: 0.7,
                                type: "spring",
                                bounce: 0.5
                            }}
                        />

                        <motion.h3
                            className="text-xl font-bold text-center"
                            initial={{ y: 20, opacity: 0 }}
                            animate={{ y: 0, opacity: 1 }}
                            transition={{ delay: 0.3 }}
                        >
                            🎉 새로운 뱃지를 획득했어요! 🎉
                        </motion.h3>

                        <motion.p
                            className="text-lg font-semibold text-center bg-gradient-to-r from-cyan-500 to-blue-500 bg-clip-text text-transparent"
                            initial={{ y: 20, opacity: 0 }}
                            animate={{ y: 0, opacity: 1 }}
                            transition={{ delay: 0.4 }}
                        >
                            {badge.title}
                        </motion.p>

                        <motion.p
                            className="text-sm text-gray-500 dark:text-gray-400 text-center"
                            initial={{ y: 20, opacity: 0 }}
                            animate={{ y: 0, opacity: 1 }}
                            transition={{ delay: 0.5 }}
                        >
                            {badge.description}
                        </motion.p>

                        <motion.div
                            initial={{ y: 20, opacity: 0 }}
                            animate={{ y: 0, opacity: 1 }}
                            transition={{ delay: 0.6 }}
                        >
                            <Button
                                onClick={onClose}
                                className="mt-4 bg-gradient-to-r from-cyan-500 to-blue-500 hover:from-cyan-600 
                                         hover:to-blue-600 transition-all duration-300 shadow-lg 
                                         hover:shadow-cyan-500/50"
                            >
                                확인
                            </Button>
                        </motion.div>
                    </motion.div>
                </DialogContent>
            </Dialog>
        </>
    );
}