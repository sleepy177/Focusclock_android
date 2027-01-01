package com.focusclock.android.l10n

import com.focusclock.android.data.AppLanguage
import com.focusclock.android.data.ClockMode
import com.focusclock.android.data.CognitiveLoad
import com.focusclock.android.data.FocusTaskPriority
import com.focusclock.android.data.ReadinessLevel
import com.focusclock.android.data.StatsRange
import com.focusclock.android.data.SurfaceAppearance

class L10n(val lang: AppLanguage) {
    private fun t(zh: String, en: String, ko: String, ja: String, ru: String): String = when (lang) {
        AppLanguage.ZH_HANS -> zh
        AppLanguage.EN -> en
        AppLanguage.KO -> ko
        AppLanguage.JA -> ja
        AppLanguage.RU -> ru
    }

    val appTitle get() = t("自律钟", "FocusClock", "집중 시계", "集中時計", "FocusClock")
    val tabTimer get() = t("专注", "Focus", "집중", "集中", "Фокус")
    val tabTasks get() = t("任务", "Tasks", "할 일", "タスク", "Задачи")
    val tabTimeline get() = t("洞察", "Insights", "인사이트", "インサイト", "Обзор")
    val tabReadiness get() = t("准备度", "Readiness", "컨디션", "準備度", "Готовность")
    val tabSettings get() = t("设置", "Settings", "설정", "設定", "Настройки")

    val countdown get() = t("倒计时", "Countdown", "카운트다운", "カウントダウン", "Таймер")
    val stopwatch get() = t("正计时", "Stopwatch", "스톱워치", "ストップウォッチ", "Секундомер")
    fun modeName(mode: ClockMode) = if (mode == ClockMode.COUNTDOWN) countdown else stopwatch

    val start get() = t("开始", "Start", "시작", "開始", "Старт")
    val pause get() = t("暂停", "Pause", "일시정지", "一時停止", "Пауза")
    val resume get() = t("继续", "Resume", "재개", "再開", "Продолжить")
    val end get() = t("结束", "End", "종료", "終了", "Завершить")
    val confirmEnd get() = t("再点确认结束", "Tap to end", "다시 탭해 종료", "もう一度押して終了", "Нажмите ещё раз")
    val rest get() = t("休息", "Rest", "휴식", "休憩", "Перерыв")
    val skip get() = t("跳过", "Skip", "건너뛰기", "スキップ", "Пропустить")
    val continueFocus get() = t("继续", "Continue", "계속", "続ける", "Продолжить")
    val recover get() = t("降级恢复", "Recover", "회복 모드", "回復", "Восстановление")
    val postRestTitle get() = t("本轮专注已完成", "Session Complete", "집중 완료", "セッション完了", "Сессия завершена")
    val postRecoverTitle get() = t("专注已提前中断", "Session Interrupted", "집중 중단됨", "中断されました", "Сессия прервана")
    val wheelDuration get() = t("时长滚轮", "Duration Wheel", "시간 휠", "時間ホイール", "Колесо времени")
    val freeFocus get() = t("自由专注", "Free Focus", "자유 집중", "フリー集中", "Свободный фокус")

    val newTask get() = t("新建任务", "New Task", "새 할 일", "新規タスク", "Новая задача")
    val editTask get() = t("编辑任务", "Edit Task", "할 일 수정", "タスク編集", "Изменить")
    val activeTasks get() = t("进行中", "Active", "진행 중", "進行中", "Активные")
    val completedTasks get() = t("已完成", "Completed", "완료됨", "完了", "Завершённые")
    val emptyTasks get() = t("暂无进行中任务，点击上方新建", "No active tasks yet", "진행 중인 할 일이 없습니다", "進行中のタスクはありません", "Нет активных задач")
    val taskTitle get() = t("任务名称", "Title", "제목", "タイトル", "Название")
    val taskCategory get() = t("类别（可选）", "Category (optional)", "분류(선택)", "カテゴリ(任意)", "Категория")
    val dueDate get() = t("截止日期", "Due Date", "마감일", "期限日", "Срок")
    val markDone get() = t("标记完成", "Mark Done", "완료 표시", "完了にする", "Выполнено")
    val reopen get() = t("重新打开", "Reopen", "다시 열기", "再開する", "Открыть снова")
    val delete get() = t("删除", "Delete", "삭제", "削除", "Удалить")
    val save get() = t("保存", "Save", "저장", "保存", "Сохранить")
    val cancel get() = t("取消", "Cancel", "취소", "キャンセル", "Отмена")
    val back get() = t("返回", "Back", "뒤로", "戻る", "Назад")

    fun priorityName(p: FocusTaskPriority) = when (p) {
        FocusTaskPriority.LOW -> t("低", "Low", "낮음", "低", "Низкий")
        FocusTaskPriority.NORMAL -> t("普通", "Normal", "보통", "標準", "Обычный")
        FocusTaskPriority.HIGH -> t("高", "High", "높음", "高", "Высокий")
    }

    fun loadName(l: CognitiveLoad) = when (l) {
        CognitiveLoad.HIGH -> t("高负荷", "High Load", "고부하", "高負荷", "Высокая")
        CognitiveLoad.MEDIUM -> t("中负荷", "Medium", "중간", "中負荷", "Средняя")
        CognitiveLoad.LOW -> t("低负荷", "Low Load", "저부하", "低負荷", "Низкая")
        CognitiveLoad.RECOVERY -> t("恢复", "Recovery", "회복", "回復", "Восст.")
    }

    fun rangeName(r: StatsRange) = when (r) {
        StatsRange.DAY -> t("日", "Day", "일", "日", "День")
        StatsRange.WEEK -> t("周", "Week", "주", "週", "Неделя")
        StatsRange.MONTH -> t("月", "Month", "월", "月", "Месяц")
    }

    fun levelName(l: ReadinessLevel) = when (l) {
        ReadinessLevel.LOW -> t("低能量 · 建议轻量短时", "Low · keep it light", "낮음 · 가볍게", "低め・短時間推奨", "Низкая")
        ReadinessLevel.MODERATE -> t("平稳 · 标准节奏", "Moderate · steady", "보통 · 안정적", "標準・安定", "Средняя")
        ReadinessLevel.HIGH -> t("饱满 · 适合深度心流", "High · deep flow", "높음 · 깊은 몰입", "良好・深い集中", "Высокая")
    }

    fun appearanceName(a: SurfaceAppearance) = when (a) {
        SurfaceAppearance.LIQUID_GLASS -> t("液态玻璃", "Liquid Glass", "리퀴드 글래스", "リキッドグラス", "Жидкое стекло")
        SurfaceAppearance.FLUID -> t("流体", "Fluid", "플루이드", "フルイド", "Флюид")
    }

    val openReadiness get() = t("查看准备度", "Readiness", "컨디션 상세", "準備度の詳細", "Готовность")
    val dayDetail get() = t("当日明细", "Day Details", "당일 상세", "当日の詳細", "За день")
    val prevPeriod get() = t("上一期", "Prev", "이전", "前へ", "Назад")
    val nextPeriod get() = t("下一期", "Next", "다음", "次へ", "Далее")
    val readinessScore get() = t("综合准备度", "Readiness Score", "종합 컨디션", "総合準備度", "Оценка готовности")
    val sleepMetric get() = t("睡眠时长比（7日基线）", "Sleep ratio (vs 7d)", "수면 비율", "睡眠比率", "Сон (к 7д)")
    val rhrMetric get() = t("静息心率差值 (bpm)", "RHR delta (bpm)", "안정 시 심박 차", "安静時心拍差", "Дельта ЧСС")
    val hrvMetric get() = t("HRV 恢复比", "HRV ratio", "HRV 비율", "HRV 比率", "Коэфф. ВСР")
    val loadMetric get() = t("昨日活动负荷比", "Yesterday load ratio", "전일 활동량 비율", "前日負荷比率", "Нагрузка вчера")
    val applyRec get() = t("应用推荐时长", "Apply recommended", "추천 시간 적용", "推奨時間を適用", "Применить")
    val emptyStats get() = t("当前周期暂无专注记录", "No records in this range", "기록이 없습니다", "記録がありません", "Нет записей")

    val surfaceMode get() = t("材质模式", "Surface Style", "재질 모드", "サーフェス", "Стиль")
    val themeColor get() = t("主题色板", "Theme Swatches", "테마 색상", "テーマカラー", "Цвет темы")
    val bgColor get() = t("背景色板", "Background Swatches", "배경 색상", "背景カラー", "Цвет фона")
    val pickBgImage get() = t("添加背景图片", "Add Background Image", "배경 이미지 추가", "背景画像を追加", "Добавить фон")
    val bgBlur get() = t("背景模糊度", "Background Blur", "배경 흐림", "背景ぼかし", "Размытие фона")
    val mottoLabel get() = t("顶部格言", "Motto", "좌우명", "モットー", "Девиз")
    val mottoHint get() = t("输入一句激励自己的话", "Write a short motto", "짧은 문구 입력", "短い言葉を入力", "Короткий девиз")
    val languageLabel get() = t("界面语言", "Language", "언어", "言語", "Язык")
    val darkMode get() = t("深色模式", "Dark Mode", "다크 모드", "ダークモード", "Тёмная тема")
    val soundEnabled get() = t("结束提示音", "Completion Sound", "완료 알림음", "完了サウンド", "Звук завершения")
    val soundPreview get() = t("试听", "Preview", "미리듣기", "試聴", "Тест")
    val healthSync get() = t("健康数据同步", "Health Connect Sync", "헬스 동기화", "ヘルスケア連携", "Синхронизация")
    val buddyTitle get() = t("专注伙伴", "Focus Companion", "집중 친구", "集中パートナー", "Компаньон")
}
