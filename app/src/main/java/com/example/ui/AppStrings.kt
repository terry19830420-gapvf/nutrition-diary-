package com.example.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.ActivityLevel
import com.example.data.ConfidenceLevel
import com.example.data.DietGoal
import com.example.data.Gender
import com.example.data.MealType
import com.example.data.NutrientCategory

enum class AppLanguage(val code: String, val toggleLabel: String) {
    ZH_TW("zh-TW", "中 / EN"),
    EN("en", "EN / 中")
}

data class AppStrings(
    val language: AppLanguage,
    // Nav tabs
    val tabToday: String,
    val tabAnalyze: String,
    val tabCalendar: String,
    val tabTrends: String,
    val tabProfile: String,
    // Common
    val cancel: String,
    val close: String,
    val save: String,
    val delete: String,
    val edit: String,
    val add: String,
    val retry: String,
    val kcalUnit: String,
    val estimatedRefBadge: String,
    val confidencePrefix: String,
    val alertBannerTitle: String,
    val targetPrefix: String,
    val saveAsTemplateCd: String,
    val editMealCd: String,
    val deleteMealCd: String,
    val goText: String,
    // Today
    val todayTitle: String,
    val adjustGoals: String,
    val setupProfile: String,
    val backupNeverBanner: String,
    val backupDaysBanner: (Int) -> String,
    val remainingKcal: String,
    val overKcal: String,
    val protein: String,
    val carbs: String,
    val fat: String,
    val gapHintPrefix: String,
    val actionScanMeal: String,
    val actionScanMenu: String,
    val actionCopyYesterday: String,
    val actionManualAdd: String,
    val nutrientBreakdownTitle: String,
    val todayMealsHeader: (Int) -> String,
    val addMealInline: String,
    val emptyTodayTitle: String,
    val emptyTodayBody: String,
    val emptyTodayCta: String,
    // Quick Manual Entry
    val quickAddTitle: String,
    val quickAddSubtitle: String,
    val quickAddFieldLabel: String,
    val quickAddPlaceholder: String,
    val quickAddExamplesLabel: String,
    val quickAddExamples: List<String>,
    val quickAddAiButton: String,
    val quickAddSaveNameOnlyButton: String,
    val quickAddAnalyzing: String,
    val quickAddErrorEmpty: String,
    // Analyze
    val analyzeEyebrow: String,
    val analyzeTitle: String,
    val modeMeal: String,
    val modeMenu: String,
    val modeMealRes: String,
    val modeMenuRes: String,
    val modeMealDesc: String,
    val modeMenuDesc: String,
    val modeMenuRemainingHint: (Int) -> String,
    val heroOverlayMeal: String,
    val heroOverlayMenu: String,
    val cameraButton: String,
    val galleryButton: String,
    val noteHintMeal: String,
    val noteHintMenu: String,
    val startMealAnalysis: String,
    val startMenuAnalysis: String,
    val manualFallbackIdle: String,
    val analyzingMealMsg: String,
    val analyzingMenuMsg: String,
    val analyzingSubtitle: String,
    val analysisFailedTitle: String,
    val switchToManual: String,
    val estTotalKcalPrefix: String,
    val quickAdjustTitle: String,
    val analysisNotesPrefix: String,
    val reviewAndSaveMeal: String,
    val detectedLangTitle: String,
    val recommendedTag: (Int) -> String,
    val reasonPrefix: String,
    val saveBilingualButton: String,
    val addToTodayButton: String,
    // Calendar
    val calendarEyebrow: String,
    val calendarTitle: String,
    val yearMonthFmt: (Int, Int) -> String,
    val weekDays: List<String>,
    val legendOnTrack: String,
    val legendOver: String,
    val snapshotLockedNote: String,
    val snapshotFallbackNote: String,
    val calendarGapPrefix: String,
    val dayMealsHeader: (Int) -> String,
    val addBackfillMeal: String,
    val emptyDayText: String,
    val prevMonthCd: String,
    val nextMonthCd: String,
    // Trends & Templates
    val trendsEyebrow: String,
    val trendsTitle: String,
    val subtabTrends: String,
    val subtabTemplates: String,
    val rangeAvgLabel: (Int) -> String,
    val dailyKcalChartTitle: String,
    val loggedDaysLabel: (Int, Int) -> String,
    val chartEmptyMsg: String,
    val chartLegend: (Int, Int) -> String,
    val topDeficitsTitle: (Int) -> String,
    val deficitsEmptyMsg: String,
    val topExcessTitle: String,
    val excessEmptyMsg: String,
    val noExcessMsg: String,
    val avgPrefix: String,
    val copyYesterdayCardTitle: String,
    val copyYesterdayCardSub: String,
    val copyYesterdayBtn: String,
    val myTemplatesHeader: (Int) -> String,
    val templatesEmptyMsg: String,
    val joinBtn: String,
    val bilingualLibraryTitle: String,
    val allFilterLabel: String,
    val customSavedBadge: String,
    // Profile
    val profileEyebrow: String,
    val profileTitle: String,
    val storageCardTitle: String,
    val backupNeverBadge: String,
    val backupDaysBadge: (Int) -> String,
    val storageCardBody: String,
    val exportJsonBtn: String,
    val importJsonBtn: String,
    val aiConnectedTitle: String,
    val aiConnectedBody: String,
    val basicInfoTitle: String,
    val ageLabel: String,
    val heightLabel: String,
    val weightLabel: String,
    val goalLabel: String,
    val activityLabel: String,
    val restrictionsLabel: String,
    val preferencesLabel: String,
    val saveProfileBtn: String,
    val saveProfileFootnote: String,
    val targetPreviewTitle: String,
    val targetPreviewDisclaimer: String,
    val targetPreviewKcal: (Int) -> String,
    val targetPreviewMacro: String,
    val targetPreviewVitamin: String,
    val targetPreviewMineral: String,
    val targetPreviewOmega: String,
    // Meal Editor
    val editorTitleEdit: String,
    val editorTitleConfirm: String,
    val mealNameLabel: String,
    val originalNamePrefix: String,
    val itemsHeader: (Int) -> String,
    val addItemBtn: String,
    val ingredientLabel: String,
    val notesFieldLabel: String,
    val savePlusTemplateBtn: String,
    val updateRecordBtn: String,
    val confirmSaveBtn: String,
    // Weight & unambiguous trace mineral labels
    val totalWeightLabel: String,
    val weightEditHint: String,
    val itemWeightLabel: String,
    val weightUnitShort: String,
    val quickAddWeightNote: String,
    val removeItemCd: String,
    val mineralIodineShort: String,
    val mineralCopperShort: String,
    val mineralArsenicShort: String,
    val editorKcalLabel: String,
    val editorProteinLabel: String,
    val editorCarbsLabel: String,
    val editorFatLabel: String,
    val decreaseWeightCd: String,
    val increaseWeightCd: String,
    val originalEstWeightFmt: (Int) -> String,
    val resetWeightBtn: String,
    val missingWeightMsg: String,
    val aiEstimateWeightBtn: String,
    val estimatingWeightMsg: String,
    val applyBaselineWeightBtn: String,
    val sliderWeightCd: String,
    // Toasts
    val toastProfileSaved: String,
    val toastSavedMeal: (String, String) -> String,
    val toastSavedWithTemplate: String,
    val toastSavedDishHint: (String) -> String,
    val toastDeletedMeal: (String) -> String,
    val toastCopiedYesterday: (Int) -> String,
    val toastNoYesterdayMeals: String,
    val toastSavedTemplate: (String) -> String,
    val toastAppliedTemplate: (String, String) -> String,
    val toastRemovedTemplate: String,
    val toastRemovedHint: String,
    val toastExportSuccess: String,
    val toastImportSuccess: (Int) -> String
)

val ZhTwStrings = AppStrings(
    language = AppLanguage.ZH_TW,
    tabToday = "今日",
    tabAnalyze = "拍照辨識",
    tabCalendar = "日曆",
    tabTrends = "趨勢模板",
    tabProfile = "個人設定",
    cancel = "取消",
    close = "關閉",
    save = "儲存",
    delete = "刪除",
    edit = "編輯",
    add = "新增",
    retry = "重試分析",
    kcalUnit = "kcal",
    estimatedRefBadge = "估算參考值",
    confidencePrefix = "信心度：",
    alertBannerTitle = "飲食禁忌／過敏原提醒",
    targetPrefix = "目標",
    saveAsTemplateCd = "存為常用模板",
    editMealCd = "編輯餐點",
    deleteMealCd = "刪除餐點",
    goText = "前往",
    todayTitle = "今日飲食總覽",
    adjustGoals = "調整目標",
    setupProfile = "設定個人檔案",
    backupNeverBanner = "尚未建立本機 JSON 備份，點此前往備份",
    backupDaysBanner = { days -> "距離上次備份已 $days 天，建議匯出備份" },
    remainingKcal = "剩餘熱量",
    overKcal = "超出熱量",
    protein = "蛋白質",
    carbs = "碳水化合物",
    fat = "脂肪",
    gapHintPrefix = "今日待補強：",
    actionScanMeal = "拍餐點",
    actionScanMenu = "拍菜單",
    actionCopyYesterday = "複製昨日",
    actionManualAdd = "手動記",
    nutrientBreakdownTitle = "營養素達標明細",
    todayMealsHeader = { count -> "本日餐點紀錄（$count）" },
    addMealInline = "+ 新增餐點",
    emptyTodayTitle = "今天還沒記錄餐點",
    emptyTodayBody = "拍一張餐點快速估算熱量與微量營養，或直接輸入主餐名稱快速記錄。",
    emptyTodayCta = "開始拍照紀錄",
    quickAddTitle = "快速手動記錄",
    quickAddSubtitle = "只要輸入主餐名稱，免填繁瑣數字！",
    quickAddFieldLabel = "主餐名稱",
    quickAddPlaceholder = "例如：八方雲集酸辣麵、越南牛肉河粉",
    quickAddExamplesLabel = "快速帶入範例",
    quickAddExamples = listOf("八方雲集酸辣麵", "越南牛肉河粉", "韓式部隊鍋", "雞胸肉便當", "鮭魚味噌定食"),
    quickAddAiButton = "AI 估算營養並記錄",
    quickAddSaveNameOnlyButton = "先只存名稱",
    quickAddAnalyzing = "AI 正在估算這道餐點的營養素…",
    quickAddErrorEmpty = "請先輸入主餐名稱",
    analyzeEyebrow = "AI 視覺辨識",
    analyzeTitle = "拍照紀錄與多語言菜單",
    modeMeal = "拍餐點紀錄",
    modeMenu = "拍菜單分析",
    modeMealRes = "壓縮 ~1024px",
    modeMenuRes = "高解析 ~1800px",
    modeMealDesc = "已點餐 · 估算熱量／維生素／礦物質／Omega",
    modeMenuDesc = "點餐前 · 自動偵測任何語言菜單並推薦 1–3 道菜",
    modeMenuRemainingHint = { kcal -> "將參考你今日剩餘約 $kcal kcal 與營養缺口" },
    heroOverlayMeal = "拍下餐點，一鍵分析營養素與隱藏熱量",
    heroOverlayMenu = "拍下異國或中文菜單，免選語言即時翻譯推薦",
    cameraButton = "相機拍照",
    galleryButton = "相簿選圖",
    noteHintMeal = "補充說明（選填：如半碗飯、沒喝湯、橄欖油）",
    noteHintMenu = "補充說明（選填：如不吃香菜、兩人分食）",
    startMealAnalysis = "開始 AI 餐點分析",
    startMenuAnalysis = "自動偵測語言並分析菜單",
    manualFallbackIdle = "想直接輸入主餐名稱？點此快速記錄",
    analyzingMealMsg = "正在壓縮餐點照片（~1024px）並辨識營養素…",
    analyzingMenuMsg = "正在保留高解析度（~1800px）、自動偵測語言並分析菜單…",
    analyzingSubtitle = "使用 Firebase AI Logic 加密連線分析中…",
    analysisFailedTitle = "分析失敗",
    switchToManual = "改用手動輸入",
    estTotalKcalPrefix = "估算總熱量：",
    quickAdjustTitle = "隱藏熱量與油脂一鍵修正",
    analysisNotesPrefix = "辨識備註：",
    reviewAndSaveMeal = "檢視細項並寫入指定日期",
    detectedLangTitle = "自動偵測語言結果",
    recommendedTag = { rank -> "推薦 #$rank" },
    reasonPrefix = "推薦理由：",
    saveBilingualButton = "收藏雙語",
    addToTodayButton = "加入今日",
    calendarEyebrow = "歷史回溯",
    calendarTitle = "月曆與每日快照",
    yearMonthFmt = { y, m -> "$y 年 $m 月" },
    weekDays = listOf("一", "二", "三", "四", "五", "六", "日"),
    legendOnTrack = "達標／控制中",
    legendOver = "超過目標",
    snapshotLockedNote = "已套用當日 targetSnapshot 基準",
    snapshotFallbackNote = "尚未鎖定紀錄，暫以目前目標顯示",
    calendarGapPrefix = "當日缺口提醒：",
    dayMealsHeader = { count -> "當日餐點（$count）" },
    addBackfillMeal = "補記餐點",
    emptyDayText = "此日期尚無飲食紀錄。",
    prevMonthCd = "上個月",
    nextMonthCd = "下個月",
    trendsEyebrow = "洞察與效率",
    trendsTitle = "趨勢與常用模板",
    subtabTrends = "營養趨勢",
    subtabTemplates = "模板與雙語庫",
    rangeAvgLabel = { days -> "近 $days 天平均" },
    dailyKcalChartTitle = "每日熱量變化",
    loggedDaysLabel = { logged, total -> "已紀錄 $logged/$total 天" },
    chartEmptyMsg = "尚無紀錄可繪製趨勢圖，完成幾餐紀錄後即會自動統計。",
    chartLegend = { target, actual -> "虛線為區間平均目標 $target kcal · 區間實際平均 $actual kcal" },
    topDeficitsTitle = { days -> "近 $days 天最缺 Top 3" },
    deficitsEmptyMsg = "紀錄累積後自動分析缺口",
    topExcessTitle = "最常超標",
    excessEmptyMsg = "待累積資料",
    noExcessMsg = "目前無明顯超標",
    avgPrefix = "平均 ",
    copyYesterdayCardTitle = "一鍵複製昨日餐點",
    copyYesterdayCardSub = "省下重複拍照與 API 額度",
    copyYesterdayBtn = "複製昨日",
    myTemplatesHeader = { count -> "我的常用餐點模板（$count）" },
    templatesEmptyMsg = "尚未建立常用模板。在「今日」餐點卡片點擊書籤圖示，或於儲存餐點時選擇「儲存＋模板」，即可將常吃組合存放在這裡。",
    joinBtn = "加入",
    bilingualLibraryTitle = "外食雙語菜名與菜系提示庫",
    allFilterLabel = "全部",
    customSavedBadge = "自訂收藏",
    profileEyebrow = "個人化設定",
    profileTitle = "個人檔案與資料備份",
    storageCardTitle = "本機安全儲存（Room SQLite）",
    backupNeverBadge = "尚未備份",
    backupDaysBadge = { days -> "距上次 $days 天" },
    storageCardBody = "所有餐點、縮圖路徑、模板與 targetSnapshot 均儲存於手機本機，不需帳號或伺服器。建議定期匯出 JSON 備份以防換機遺失。",
    exportJsonBtn = "匯出 JSON",
    importJsonBtn = "匯入還原",
    aiConnectedTitle = "Gemini 視覺辨識已安全連線",
    aiConnectedBody = "透過 Firebase AI Logic 與 App Check 驗證呼叫模型，免填寫或寫死 API Key；網路離線或辨識失敗時可隨時切換手動輸入。",
    basicInfoTitle = "基本身體資料",
    ageLabel = "年齡",
    heightLabel = "身高 cm",
    weightLabel = "體重 kg",
    goalLabel = "目標設定",
    activityLabel = "活動量係數",
    restrictionsLabel = "飲食禁忌（辨識與菜單將主動警示）",
    preferencesLabel = "飲食偏好（推薦菜單優先考量）",
    saveProfileBtn = "儲存個人檔案並更新基準",
    saveProfileFootnote = "※ 儲存後僅更新未來與尚未鎖定的當日目標；歷史紀錄保留當時的 targetSnapshot。",
    targetPreviewTitle = "每日營養基準預覽（Mifflin-St Jeor）",
    targetPreviewDisclaimer = "以下數值為一般成人估算參考值，非醫療診斷建議。",
    targetPreviewKcal = { kcal -> "熱量目標：$kcal kcal" },
    targetPreviewMacro = "巨量：",
    targetPreviewVitamin = "維生素：",
    targetPreviewMineral = "礦物質：",
    targetPreviewOmega = "Omega：",
    editorTitleEdit = "編輯餐點紀錄",
    editorTitleConfirm = "確認與微調餐點",
    mealNameLabel = "餐點名稱",
    originalNamePrefix = "原文菜名：",
    itemsHeader = { count -> "食材明細（$count）" },
    addItemBtn = "新增食材",
    ingredientLabel = "食材",
    notesFieldLabel = "備註（醬料、烹調用油等）",
    savePlusTemplateBtn = "儲存＋模板",
    updateRecordBtn = "更新紀錄",
    confirmSaveBtn = "確認儲存",
    totalWeightLabel = "預估總重量",
    weightEditHint = "修改克數將自動等比例重算熱量、巨量、維生素、礦物質與 Omega",
    itemWeightLabel = "重量 g",
    weightUnitShort = "g",
    quickAddWeightNote = "AI 會自動估算餐點克數（g），之後可隨時微調並等比例重算營養",
    removeItemCd = "移除食材",
    mineralIodineShort = "碘",
    mineralCopperShort = "銅",
    mineralArsenicShort = "砷",
    editorKcalLabel = "熱量 kcal",
    editorProteinLabel = "蛋白 g",
    editorCarbsLabel = "碳水 g",
    editorFatLabel = "脂肪 g",
    decreaseWeightCd = "減少 50 公克",
    increaseWeightCd = "增加 50 公克",
    originalEstWeightFmt = { g -> "AI 原估算 $g g" },
    resetWeightBtn = "重設 1.0x",
    missingWeightMsg = "這筆紀錄尚未保存重量估算，可由 AI 一鍵補估或手動拖拉設定基準",
    aiEstimateWeightBtn = "AI 估算總重量",
    estimatingWeightMsg = "正在估算各食材重量（g）…",
    applyBaselineWeightBtn = "套用此總重",
    sliderWeightCd = "調整餐點總重量滑桿",
    toastProfileSaved = "已儲存個人檔案與最新每日參考目標",
    toastSavedMeal = { title, date -> "已儲存「$title」至 $date" },
    toastSavedWithTemplate = "已儲存餐點紀錄並加入常用模板",
    toastSavedDishHint = { title -> "已將「$title」收藏至雙語菜名庫" },
    toastDeletedMeal = { title -> "已刪除「$title」" },
    toastCopiedYesterday = { count -> "已複製昨日 $count 筆餐點紀錄" },
    toastNoYesterdayMeals = "昨日沒有可複製的餐點紀錄",
    toastSavedTemplate = { title -> "已存為常用模板「$title」" },
    toastAppliedTemplate = { title, date -> "已加入「$title」到 $date" },
    toastRemovedTemplate = "已移除常用模板",
    toastRemovedHint = "已移除雙語對照紀錄",
    toastExportSuccess = "備份 JSON 匯出成功！",
    toastImportSuccess = { count -> "備份匯入成功！共還原／合併 $count 筆餐點紀錄" }
)

val EnStrings = AppStrings(
    language = AppLanguage.EN,
    tabToday = "Today",
    tabAnalyze = "Scan",
    tabCalendar = "Calendar",
    tabTrends = "Trends",
    tabProfile = "Profile",
    cancel = "Cancel",
    close = "Close",
    save = "Save",
    delete = "Delete",
    edit = "Edit",
    add = "Add",
    retry = "Retry",
    kcalUnit = "kcal",
    estimatedRefBadge = "Est. Reference",
    confidencePrefix = "Confidence: ",
    alertBannerTitle = "Dietary Restriction / Allergen Alert",
    targetPrefix = "Goal",
    saveAsTemplateCd = "Save as template",
    editMealCd = "Edit meal",
    deleteMealCd = "Delete meal",
    goText = "Open",
    todayTitle = "Today's Nutrition",
    adjustGoals = "Edit Goals",
    setupProfile = "Set Profile",
    backupNeverBanner = "No local JSON backup yet. Tap to back up.",
    backupDaysBanner = { days -> "Last backup was $days days ago. Consider exporting." },
    remainingKcal = "Remaining",
    overKcal = "Over Target",
    protein = "Protein",
    carbs = "Carbs",
    fat = "Fat",
    gapHintPrefix = "Top gaps today: ",
    actionScanMeal = "Scan Meal",
    actionScanMenu = "Scan Menu",
    actionCopyYesterday = "Copy Yday",
    actionManualAdd = "Quick Add",
    nutrientBreakdownTitle = "Nutrient Breakdown",
    todayMealsHeader = { count -> "Today's Meals ($count)" },
    addMealInline = "+ Add Meal",
    emptyTodayTitle = "No meals logged yet",
    emptyTodayBody = "Snap a meal photo for full nutrient estimates, or just type a dish name to log quickly.",
    emptyTodayCta = "Scan Your Meal",
    quickAddTitle = "Quick Meal Log",
    quickAddSubtitle = "Just type the dish name — no numbers needed!",
    quickAddFieldLabel = "Dish / Meal Name",
    quickAddPlaceholder = "e.g., Taiwanese Hot & Sour Noodles, Beef Pho",
    quickAddExamplesLabel = "Quick examples",
    quickAddExamples = listOf("八方雲集酸辣麵", "Vietnamese Beef Pho", "Korean Army Stew", "Grilled Chicken Bento", "Salmon Miso Set"),
    quickAddAiButton = "AI Estimate & Log",
    quickAddSaveNameOnlyButton = "Save Name Only",
    quickAddAnalyzing = "Estimating nutrients for this dish…",
    quickAddErrorEmpty = "Please enter a dish name first",
    analyzeEyebrow = "AI Vision",
    analyzeTitle = "Meal & Menu Scanner",
    modeMeal = "Meal Log",
    modeMenu = "Menu Analyzer",
    modeMealRes = "Scaled ~1024px",
    modeMenuRes = "HD ~1800px",
    modeMealDesc = "Post-order · Estimates calories, vitamins, minerals & Omega",
    modeMenuDesc = "Pre-order · Auto-detects any language & picks 1–3 dishes",
    modeMenuRemainingHint = { kcal -> "Uses today's ~$kcal kcal remaining & nutrient gaps" },
    heroOverlayMeal = "Snap a dish to estimate nutrients & hidden oils",
    heroOverlayMenu = "Snap any foreign menu for instant translation & picks",
    cameraButton = "Camera",
    galleryButton = "Gallery",
    noteHintMeal = "Optional note (e.g., half rice, no soup, olive oil)",
    noteHintMenu = "Optional note (e.g., no cilantro, sharing for 2)",
    startMealAnalysis = "Analyze Meal Photo",
    startMenuAnalysis = "Detect Language & Analyze Menu",
    manualFallbackIdle = "Prefer typing just the dish name? Quick add",
    analyzingMealMsg = "Compressing photo (~1024px) & estimating nutrients…",
    analyzingMenuMsg = "Keeping HD (~1800px), detecting language & reading menu…",
    analyzingSubtitle = "Connected securely via Firebase AI Logic…",
    analysisFailedTitle = "Analysis Failed",
    switchToManual = "Quick Add Instead",
    estTotalKcalPrefix = "Estimated Total: ",
    quickAdjustTitle = "One-tap Hidden Calorie & Oil Fixes",
    analysisNotesPrefix = "Notes: ",
    reviewAndSaveMeal = "Review Details & Save",
    detectedLangTitle = "Detected Languages",
    recommendedTag = { rank -> "Pick #$rank" },
    reasonPrefix = "Why: ",
    saveBilingualButton = "Save Bilingual",
    addToTodayButton = "Add to Today",
    calendarEyebrow = "History",
    calendarTitle = "Calendar & Snapshots",
    yearMonthFmt = { y, m -> "$y / %02d".format(m) },
    weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    legendOnTrack = "On Target",
    legendOver = "Over Goal",
    snapshotLockedNote = "Using locked targetSnapshot from this day",
    snapshotFallbackNote = "No snapshot locked yet — showing current target",
    calendarGapPrefix = "Daily gaps: ",
    dayMealsHeader = { count -> "Meals ($count)" },
    addBackfillMeal = "Add Meal",
    emptyDayText = "No meals recorded on this date.",
    prevMonthCd = "Previous month",
    nextMonthCd = "Next month",
    trendsEyebrow = "Insights",
    trendsTitle = "Trends & Templates",
    subtabTrends = "Trends",
    subtabTemplates = "Templates & Phrases",
    rangeAvgLabel = { days -> "$days-Day Avg" },
    dailyKcalChartTitle = "Daily Calories",
    loggedDaysLabel = { logged, total -> "$logged/$total days logged" },
    chartEmptyMsg = "Log a few meals to unlock your calorie & nutrient trend chart.",
    chartLegend = { target, actual -> "Dashed: Avg Goal $target kcal · Actual Avg $actual kcal" },
    topDeficitsTitle = { days -> "Top 3 Gaps ($days d)" },
    deficitsEmptyMsg = "Appears once meals are logged",
    topExcessTitle = "Top Excess",
    excessEmptyMsg = "Need more data",
    noExcessMsg = "Nothing over limit",
    avgPrefix = "Avg ",
    copyYesterdayCardTitle = "Copy Yesterday's Meals",
    copyYesterdayCardSub = "Save time and skip repeat scans",
    copyYesterdayBtn = "Copy",
    myTemplatesHeader = { count -> "Saved Meal Templates ($count)" },
    templatesEmptyMsg = "No templates yet. Tap the bookmark icon on any meal card or choose Save + Template when logging.",
    joinBtn = "Add",
    bilingualLibraryTitle = "Bilingual Dining Phrasebook",
    allFilterLabel = "All",
    customSavedBadge = "Saved",
    profileEyebrow = "Settings",
    profileTitle = "Profile & Backup",
    storageCardTitle = "Local Storage (Room SQLite)",
    backupNeverBadge = "Not backed up",
    backupDaysBadge = { days -> "$days d ago" },
    storageCardBody = "All meals, thumbnails, templates, and targetSnapshots stay on your device. Export a JSON backup periodically for safety.",
    exportJsonBtn = "Export JSON",
    importJsonBtn = "Import",
    aiConnectedTitle = "Gemini Vision Connected",
    aiConnectedBody = "Powered by Firebase AI Logic & App Check — no API key needed. Manual entry is always available offline.",
    basicInfoTitle = "Body Profile",
    ageLabel = "Age",
    heightLabel = "Height cm",
    weightLabel = "Weight kg",
    goalLabel = "Goal",
    activityLabel = "Activity Level",
    restrictionsLabel = "Dietary Restrictions (auto-flagged)",
    preferencesLabel = "Preferences (for menu picks)",
    saveProfileBtn = "Save Profile & Update Targets",
    saveProfileFootnote = "Updates future targets only. Past dates preserve their original targetSnapshot.",
    targetPreviewTitle = "Daily Target Preview (Mifflin-St Jeor)",
    targetPreviewDisclaimer = "Estimated reference values for general adults, not medical advice.",
    targetPreviewKcal = { kcal -> "Daily Calories: $kcal kcal" },
    targetPreviewMacro = "Macros: ",
    targetPreviewVitamin = "Vitamins: ",
    targetPreviewMineral = "Minerals: ",
    targetPreviewOmega = "Omega: ",
    editorTitleEdit = "Edit Meal",
    editorTitleConfirm = "Review & Adjust Meal",
    mealNameLabel = "Meal Name",
    originalNamePrefix = "Original: ",
    itemsHeader = { count -> "Items ($count)" },
    addItemBtn = "Add Item",
    ingredientLabel = "Food",
    notesFieldLabel = "Notes (sauces, cooking oil, etc.)",
    savePlusTemplateBtn = "Save + Template",
    updateRecordBtn = "Update",
    confirmSaveBtn = "Save Meal",
    totalWeightLabel = "Total Weight",
    weightEditHint = "Editing grams scales calories, macros, vitamins, minerals & Omega",
    itemWeightLabel = "Weight g",
    weightUnitShort = "g",
    quickAddWeightNote = "AI estimates weight in grams (g); you can adjust it anytime to rescale nutrients",
    removeItemCd = "Remove item",
    mineralIodineShort = "Iod",
    mineralCopperShort = "Cu",
    mineralArsenicShort = "As",
    editorKcalLabel = "Calories",
    editorProteinLabel = "Protein g",
    editorCarbsLabel = "Carbs g",
    editorFatLabel = "Fat g",
    decreaseWeightCd = "Decrease 50 grams",
    increaseWeightCd = "Increase 50 grams",
    originalEstWeightFmt = { g -> "AI est. $g g" },
    resetWeightBtn = "Reset 1.0x",
    missingWeightMsg = "No weight saved yet. Use AI to estimate grams or set a baseline below.",
    aiEstimateWeightBtn = "AI Estimate Weight",
    estimatingWeightMsg = "Estimating gram weights…",
    applyBaselineWeightBtn = "Set Baseline",
    sliderWeightCd = "Adjust total meal weight slider",
    toastProfileSaved = "Profile and daily reference targets saved",
    toastSavedMeal = { title, date -> "Saved \"$title\" to $date" },
    toastSavedWithTemplate = "Meal saved and added to templates",
    toastSavedDishHint = { title -> "Saved \"$title\" to bilingual phrasebook" },
    toastDeletedMeal = { title -> "Deleted \"$title\"" },
    toastCopiedYesterday = { count -> "Copied $count meal(s) from yesterday" },
    toastNoYesterdayMeals = "No meals found for yesterday",
    toastSavedTemplate = { title -> "Saved \"$title\" as template" },
    toastAppliedTemplate = { title, date -> "Added \"$title\" to $date" },
    toastRemovedTemplate = "Template removed",
    toastRemovedHint = "Bilingual entry removed",
    toastExportSuccess = "JSON backup exported!",
    toastImportSuccess = { count -> "Backup restored: $count meal(s) merged" }
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ZH_TW -> ZhTwStrings
    AppLanguage.EN -> EnStrings
}

val LocalAppStrings = staticCompositionLocalOf { ZhTwStrings }

// Localized display helpers for domain enums and nutrient keys
fun Gender.displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.ZH_TW) label else when (this) {
    Gender.MALE -> "Male"
    Gender.FEMALE -> "Female"
}

fun ActivityLevel.displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.ZH_TW) label else when (this) {
    ActivityLevel.SEDENTARY -> "Sedentary"
    ActivityLevel.LIGHT -> "Light"
    ActivityLevel.MODERATE -> "Moderate"
    ActivityLevel.HIGH -> "Active"
    ActivityLevel.VERY_HIGH -> "Very Active"
}

fun ActivityLevel.displayDesc(lang: AppLanguage): String = if (lang == AppLanguage.ZH_TW) desc else when (this) {
    ActivityLevel.SEDENTARY -> "Desk job / little exercise"
    ActivityLevel.LIGHT -> "1–3 workouts/week"
    ActivityLevel.MODERATE -> "3–5 workouts/week"
    ActivityLevel.HIGH -> "6–7 workouts/week"
    ActivityLevel.VERY_HIGH -> "Physical job / 2x training"
}

fun DietGoal.displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.ZH_TW) label else when (this) {
    DietGoal.CUT -> "Cut"
    DietGoal.MAINTAIN -> "Maintain"
    DietGoal.BULK -> "Bulk"
}

fun MealType.displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.ZH_TW) label else when (this) {
    MealType.BREAKFAST -> "Breakfast"
    MealType.LUNCH -> "Lunch"
    MealType.DINNER -> "Dinner"
    MealType.SNACK -> "Snack"
}

fun ConfidenceLevel.displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.ZH_TW) label else when (this) {
    ConfidenceLevel.HIGH -> "High"
    ConfidenceLevel.MEDIUM -> "Med"
    ConfidenceLevel.LOW -> "Low"
}

fun NutrientCategory.displayLabel(lang: AppLanguage): String = if (lang == AppLanguage.ZH_TW) label else when (this) {
    NutrientCategory.MACRO -> "Macros"
    NutrientCategory.VITAMIN -> "Vitamins"
    NutrientCategory.MINERAL -> "Minerals"
    NutrientCategory.OMEGA -> "Omega"
}

fun localizedNutrientName(key: String, defaultZh: String, lang: AppLanguage): String {
    if (lang == AppLanguage.ZH_TW) return defaultZh
    return when (key) {
        "kcal" -> "Calories"
        "protein" -> "Protein"
        "carbs" -> "Carbs"
        "fat" -> "Fat"
        "vit_a" -> "Vitamin A"
        "vit_b12" -> "Vitamin B12"
        "folate" -> "Folate (B9)"
        "vit_c" -> "Vitamin C"
        "vit_d" -> "Vitamin D"
        "vit_e" -> "Vitamin E"
        "vit_k" -> "Vitamin K"
        "calcium" -> "Calcium"
        "iron" -> "Iron"
        "magnesium" -> "Magnesium"
        "potassium" -> "Potassium"
        "sodium" -> "Sodium (limit)"
        "zinc" -> "Zinc"
        "iodine" -> "Iodine"
        "copper" -> "Copper"
        "arsenic" -> "Arsenic (limit)"
        "omega3" -> "Omega-3"
        "omega6" -> "Omega-6"
        "omega9" -> "Omega-9"
        else -> defaultZh
    }
}

fun localizedTag(rawZh: String, lang: AppLanguage): String {
    if (lang == AppLanguage.ZH_TW) return rawZh
    return when (rawZh) {
        "乳製品" -> "Dairy"
        "海鮮" -> "Seafood"
        "甲殼類" -> "Shellfish"
        "花生" -> "Peanut"
        "堅果" -> "Tree Nuts"
        "麩質" -> "Gluten"
        "雞蛋" -> "Egg"
        "辣" -> "Spicy"
        "素食" -> "Vegetarian"
        "不吃牛" -> "No Beef"
        "不吃豬" -> "No Pork"
        "低鈉" -> "Low Sodium"
        "高蛋白" -> "High Protein"
        "低醣" -> "Low Carb"
        "原型食物" -> "Whole Foods"
        "台式料理" -> "Taiwanese"
        "越式料理" -> "Vietnamese"
        "日式料理" -> "Japanese"
        "韓式料理" -> "Korean"
        "地中海飲食" -> "Mediterranean"
        "半碗湯" -> "Half Soup"
        "少油" -> "Less Oil"
        "去醬汁" -> "No Sauce"
        "+1匙魚油" -> "+1tsp Fish Oil"
        "+1匙橄欖油" -> "+1tbsp Olive Oil"
        "飯減半" -> "Half Rice"
        "份量 0.5x" -> "Portion 0.5x"
        "份量 1.5x" -> "Portion 1.5x"
        else -> rawZh
    }
}
