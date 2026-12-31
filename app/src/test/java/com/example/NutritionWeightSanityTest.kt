package com.example

import com.example.data.ConfidenceLevel
import com.example.data.MealAnalysisDraft
import com.example.data.MealEntry
import com.example.data.MealFoodItem
import com.example.data.MealType
import com.example.data.Nutrients
import com.example.data.NutritionCalculator
import com.example.data.NutritionJsonCodec
import com.example.data.QUICK_ADJUSTMENTS
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NutritionWeightSanityTest {

    private data class MealSpec(
        val name: String,
        val items: List<ItemSpec>,
        val expectZeroNutrients: Boolean = false
    )

    private data class ItemSpec(
        val name: String,
        val portion: String,
        val weightG: Double,
        val kcal: Double,
        val proteinG: Double,
        val carbsG: Double,
        val fatG: Double,
        val sodiumMg: Double = 300.0,
        val iodineMcg: Double = 8.0,
        val copperMg: Double = 0.2,
        val arsenicMcg: Double = 0.5,
        val omega3G: Double = 0.2
    )

    private fun ItemSpec.toFoodItem(): MealFoodItem {
        val n = Nutrients(
            caloriesKcal = kcal,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            sodiumMg = sodiumMg,
            iodineMcg = iodineMcg,
            copperMg = copperMg,
            arsenicMcg = arsenicMcg,
            omega3G = omega3G
        )
        return MealFoodItem(
            name = name,
            portion = portion,
            weightG = weightG,
            nutrients = n,
            baseWeightG = weightG,
            baseNutrients = n
        )
    }

    private fun MealSpec.toDraft(): MealAnalysisDraft = MealAnalysisDraft(
        title = name,
        items = items.map { it.toFoodItem() },
        confidence = ConfidenceLevel.HIGH,
        notes = "",
        restrictionAlerts = emptyList()
    )

    private val hundredMeals: List<MealSpec> = listOf(
        // === Taiwanese (20) ===
        MealSpec("八方雲集酸辣麵", listOf(
            ItemSpec("白麵條", "1碗", 180.0, 260.0, 9.0, 52.0, 1.5),
            ItemSpec("酸辣湯料與勾芡", "1碗", 280.0, 190.0, 11.0, 18.0, 8.0, sodiumMg = 1100.0)
        )),
        MealSpec("滷肉飯便當", listOf(
            ItemSpec("白飯", "1碗", 200.0, 260.0, 5.0, 58.0, 0.5),
            ItemSpec("滷肉燥", "2匙", 60.0, 190.0, 8.0, 3.0, 16.0),
            ItemSpec("滷蛋", "1顆", 55.0, 80.0, 7.0, 1.0, 5.5),
            ItemSpec("高麗菜", "1份", 100.0, 60.0, 1.5, 5.0, 3.5)
        )),
        MealSpec("炸排骨飯", listOf(
            ItemSpec("炸排骨", "1片", 150.0, 410.0, 26.0, 18.0, 26.0),
            ItemSpec("白飯", "1碗", 220.0, 286.0, 5.5, 63.0, 0.6),
            ItemSpec("配菜拼盤", "1份", 120.0, 95.0, 3.0, 8.0, 5.5)
        )),
        MealSpec("雞腿便當", listOf(
            ItemSpec("滷雞腿", "1支", 180.0, 340.0, 30.0, 6.0, 21.0),
            ItemSpec("白飯", "1碗", 200.0, 260.0, 5.0, 58.0, 0.5),
            ItemSpec("青菜", "1份", 110.0, 75.0, 2.0, 6.0, 4.5)
        )),
        MealSpec("控肉飯", listOf(
            ItemSpec("五花控肉", "1塊", 110.0, 390.0, 17.0, 4.0, 34.0),
            ItemSpec("白飯與酸菜", "1碗", 230.0, 290.0, 5.5, 61.0, 2.0)
        )),
        MealSpec("紅燒牛肉麵", listOf(
            ItemSpec("牛腱肉", "4塊", 120.0, 220.0, 29.0, 0.0, 11.0),
            ItemSpec("粗麵條", "1碗", 200.0, 280.0, 9.5, 56.0, 1.5),
            ItemSpec("紅燒湯頭", "1碗", 350.0, 160.0, 4.0, 6.0, 13.0, sodiumMg = 1600.0)
        )),
        MealSpec("鮮蝦餛飩麵", listOf(
            ItemSpec("鮮蝦餛飩", "6顆", 120.0, 240.0, 14.0, 22.0, 10.0, iodineMcg = 35.0),
            ItemSpec("細麵與清湯", "1碗", 400.0, 250.0, 9.0, 46.0, 3.0)
        )),
        MealSpec("麻醬乾拌麵", listOf(
            ItemSpec("陽春麵", "1碗", 190.0, 260.0, 8.5, 52.0, 1.5),
            ItemSpec("麻醬", "2大匙", 40.0, 210.0, 6.0, 7.0, 18.0)
        )),
        MealSpec("脆皮臭豆腐", listOf(ItemSpec("炸臭豆腐含泡菜", "1份", 260.0, 480.0, 20.0, 34.0, 29.0))),
        MealSpec("大腸包小腸", listOf(ItemSpec("糯米腸與香腸", "1組", 230.0, 560.0, 16.0, 54.0, 31.0))),
        MealSpec("鹽酥雞拼盤", listOf(
            ItemSpec("炸雞塊", "1份", 150.0, 420.0, 28.0, 18.0, 26.0),
            ItemSpec("炸甜不辣", "1份", 100.0, 260.0, 8.0, 28.0, 13.0),
            ItemSpec("九層塔與四季豆", "1份", 70.0, 90.0, 2.0, 6.0, 6.5)
        )),
        MealSpec("蚵仔煎", listOf(ItemSpec("蚵仔煎含醬", "1盤", 240.0, 420.0, 16.0, 48.0, 18.0, iodineMcg = 65.0))),
        MealSpec("彰化肉圓", listOf(ItemSpec("炸肉圓含醬", "1顆", 200.0, 430.0, 11.0, 56.0, 18.0))),
        MealSpec("淡水阿給", listOf(ItemSpec("油豆腐冬粉與甜辣醬", "1份", 260.0, 340.0, 12.0, 42.0, 14.0))),
        MealSpec("八方招牌鍋貼10顆", listOf(ItemSpec("豬肉鍋貼", "10顆", 270.0, 580.0, 22.0, 60.0, 28.0))),
        MealSpec("小籠包8顆", listOf(ItemSpec("鮮肉小籠包", "8顆", 200.0, 440.0, 20.0, 44.0, 20.0))),
        MealSpec("起司蛋餅", listOf(ItemSpec("蛋餅皮蛋與起司", "1份", 145.0, 350.0, 15.0, 28.0, 19.0))),
        MealSpec("傳統飯糰", listOf(ItemSpec("糯米油條肉鬆酸菜", "1顆", 210.0, 520.0, 12.0, 72.0, 20.0))),
        MealSpec("燒餅油條", listOf(ItemSpec("燒餅加一根油條", "1套", 150.0, 540.0, 11.0, 60.0, 28.0))),
        MealSpec("燙青菜少肉燥", listOf(ItemSpec("地瓜葉", "1盤", 150.0, 65.0, 3.5, 6.0, 3.0))),

        // === Japanese (15) ===
        MealSpec("鮭魚味噌定食", listOf(
            ItemSpec("烤鮭魚", "1片", 130.0, 270.0, 26.0, 0.0, 18.0, omega3G = 2.4),
            ItemSpec("白飯", "1碗", 180.0, 234.0, 4.5, 52.0, 0.4),
            ItemSpec("味噌湯", "1碗", 200.0, 55.0, 4.0, 5.0, 2.0, iodineMcg = 40.0)
        )),
        MealSpec("炸豬排定食", listOf(
            ItemSpec("炸里肌豬排", "1份", 160.0, 460.0, 28.0, 22.0, 29.0),
            ItemSpec("白飯", "1碗", 200.0, 260.0, 5.0, 58.0, 0.5),
            ItemSpec("高麗菜絲", "1份", 80.0, 20.0, 1.0, 4.0, 0.1)
        )),
        MealSpec("親子丼", listOf(ItemSpec("滑蛋雞肉與白飯", "1碗", 400.0, 650.0, 32.0, 82.0, 20.0))),
        MealSpec("吉野家牛丼", listOf(ItemSpec("洋蔥牛肉與白飯", "1碗", 380.0, 690.0, 24.0, 90.0, 25.0))),
        MealSpec("豚骨拉麵", listOf(
            ItemSpec("細拉麵", "1碗", 200.0, 290.0, 10.0, 58.0, 1.5),
            ItemSpec("叉燒與溏心蛋", "1份", 100.0, 240.0, 18.0, 2.0, 18.0),
            ItemSpec("豚骨濃湯", "1碗", 350.0, 220.0, 8.0, 4.0, 19.0, sodiumMg = 1900.0)
        )),
        MealSpec("蕎麥冷麵", listOf(ItemSpec("熟蕎麥麵含沾醬", "1份", 250.0, 320.0, 12.0, 62.0, 2.0))),
        MealSpec("豆皮烏龍麵", listOf(ItemSpec("烏龍麵豆皮與高湯", "1碗", 480.0, 430.0, 15.0, 72.0, 8.0))),
        MealSpec("綜合握壽司10貫", listOf(ItemSpec("魚生與醋飯", "10貫", 320.0, 520.0, 28.0, 72.0, 12.0, iodineMcg = 45.0, omega3G = 1.6))),
        MealSpec("鮭魚生魚片丼", listOf(ItemSpec("鮭魚片與醋飯", "1碗", 350.0, 580.0, 32.0, 68.0, 19.0, omega3G = 2.6))),
        MealSpec("章魚燒8顆", listOf(ItemSpec("章魚燒含美乃滋柴魚", "8顆", 200.0, 410.0, 11.0, 46.0, 20.0))),
        MealSpec("日式玉子燒", listOf(ItemSpec("厚蛋燒", "1份", 120.0, 190.0, 13.0, 8.0, 12.0))),
        MealSpec("茶碗蒸", listOf(ItemSpec("蒸蛋含高湯", "1杯", 180.0, 110.0, 9.0, 4.0, 6.0))),
        MealSpec("納豆拌飯", listOf(
            ItemSpec("納豆", "1盒", 50.0, 100.0, 8.5, 6.0, 5.0),
            ItemSpec("白飯", "1碗", 160.0, 208.0, 4.0, 46.0, 0.4)
        )),
        MealSpec("照燒雞排", listOf(ItemSpec("去骨雞腿照燒", "1片", 170.0, 330.0, 29.0, 12.0, 18.0))),
        MealSpec("鹽烤鯖魚", listOf(ItemSpec("鯖魚半尾", "1片", 120.0, 260.0, 23.0, 0.0, 18.0, omega3G = 2.8))),

        // === Korean (12) ===
        MealSpec("韓式部隊鍋", listOf(
            ItemSpec("辛拉麵/泡麵", "1包", 120.0, 500.0, 10.0, 70.0, 19.0),
            ItemSpec("午餐肉與熱狗", "1份", 110.0, 310.0, 13.0, 6.0, 26.0),
            ItemSpec("起司片", "1片", 22.0, 70.0, 4.0, 1.0, 5.5),
            ItemSpec("年糕與豆腐", "1份", 120.0, 170.0, 8.0, 24.0, 4.5),
            ItemSpec("泡菜與蔬菜", "1份", 120.0, 60.0, 4.0, 6.0, 2.0),
            ItemSpec("部隊鍋濃湯", "1碗", 300.0, 150.0, 13.0, 3.0, 12.0, sodiumMg = 1750.0)
        )),
        MealSpec("石鍋拌飯", listOf(ItemSpec("米飯蔬菜牛肉與辣醬", "1鍋", 450.0, 640.0, 24.0, 88.0, 20.0))),
        MealSpec("辣炒年糕", listOf(ItemSpec("韓式年糕魚板辣醬", "1份", 280.0, 480.0, 10.0, 96.0, 6.0))),
        MealSpec("泡菜豆腐鍋", listOf(ItemSpec("嫩豆腐豬肉泡菜與湯", "1鍋", 520.0, 410.0, 25.0, 18.0, 26.0))),
        MealSpec("韓式洋釀炸雞", listOf(ItemSpec("炸雞塊裹甜辣醬", "1份", 250.0, 680.0, 34.0, 48.0, 39.0))),
        MealSpec("人參雞湯", listOf(ItemSpec("半隻嫩雞糯米與湯", "1鍋", 650.0, 620.0, 52.0, 36.0, 29.0))),
        MealSpec("韓式五花烤肉", listOf(ItemSpec("烤豬五花與生菜包飯", "1份", 260.0, 650.0, 28.0, 22.0, 49.0))),
        MealSpec("紫菜包飯", listOf(ItemSpec("韓式飯捲", "1條", 260.0, 410.0, 12.0, 68.0, 10.0, iodineMcg = 90.0))),
        MealSpec("海鮮煎餅", listOf(ItemSpec("煎餅含花枝蝦仁", "1盤", 240.0, 520.0, 18.0, 56.0, 25.0))),
        MealSpec("韓式水冷麵", listOf(ItemSpec("冷麵冰湯與水煮蛋", "1碗", 500.0, 440.0, 16.0, 82.0, 5.0))),
        MealSpec("大醬湯", listOf(ItemSpec("豆腐西葫蘆味噌湯", "1鍋", 380.0, 190.0, 12.0, 14.0, 9.0))),
        MealSpec("辣牛肉湯", listOf(ItemSpec("牛肉絲豆芽粉條與辣湯", "1鍋", 520.0, 390.0, 28.0, 24.0, 20.0))),

        // === Vietnamese / Thai / SE Asian (12) ===
        MealSpec("越南牛肉河粉", listOf(
            ItemSpec("熟河粉", "1碗", 220.0, 240.0, 4.5, 54.0, 0.5),
            ItemSpec("牛板腱切片", "1份", 90.0, 160.0, 22.0, 0.0, 8.0),
            ItemSpec("牛骨高湯與香草", "1碗", 400.0, 90.0, 5.0, 3.0, 6.0, sodiumMg = 1350.0)
        )),
        MealSpec("鮮蝦生春捲", listOf(ItemSpec("米紙鮮蝦豬肉與米粉", "2捲", 180.0, 230.0, 16.0, 32.0, 4.0))),
        MealSpec("越式法國麵包", listOf(ItemSpec("法國麵包燒肉醃菜", "1條", 220.0, 510.0, 22.0, 58.0, 21.0))),
        MealSpec("越式烤肉米線", listOf(ItemSpec("烤豬肉米線與魚露醬", "1碗", 360.0, 530.0, 24.0, 68.0, 18.0))),
        MealSpec("泰式打拋豬飯", listOf(ItemSpec("打拋豬白飯荷包蛋", "1盤", 420.0, 740.0, 30.0, 76.0, 34.0))),
        MealSpec("綠咖哩雞飯", listOf(ItemSpec("椰奶綠咖哩雞與白飯", "1份", 460.0, 710.0, 28.0, 68.0, 36.0))),
        MealSpec("泰式酸辣海鮮湯", listOf(ItemSpec("蝦仁菇類酸辣湯", "1碗", 380.0, 210.0, 18.0, 12.0, 10.0, iodineMcg = 40.0))),
        MealSpec("泰式青木瓜沙拉", listOf(ItemSpec("木瓜絲花生蝦米", "1盤", 200.0, 180.0, 7.0, 22.0, 7.0))),
        MealSpec("泰式炒河粉", listOf(ItemSpec("河粉蝦仁蛋豆芽花生", "1盤", 360.0, 620.0, 22.0, 78.0, 24.0))),
        MealSpec("海南雞飯", listOf(ItemSpec("白斬雞腿與雞油飯", "1份", 380.0, 670.0, 34.0, 66.0, 30.0))),
        MealSpec("肉骨茶", listOf(ItemSpec("排骨蒜頭胡椒湯", "1碗", 450.0, 360.0, 28.0, 6.0, 25.0))),
        MealSpec("新加坡叻沙麵", listOf(ItemSpec("椰奶咖哩湯麵鮮蝦蛋", "1碗", 540.0, 680.0, 24.0, 62.0, 37.0))),

        // === Western / Mediterranean / Healthy (15) ===
        MealSpec("香煎鮭魚沙拉", listOf(
            ItemSpec("香煎鮭魚", "1片", 150.0, 310.0, 30.0, 0.0, 21.0, omega3G = 2.8),
            ItemSpec("綜合生菜與油醋醬", "1大碗", 180.0, 120.0, 3.0, 8.0, 9.0)
        )),
        MealSpec("雞胸肉藜麥碗", listOf(
            ItemSpec("舒肥雞胸", "150g", 150.0, 195.0, 35.0, 0.0, 5.0),
            ItemSpec("煮熟藜麥", "1碗", 160.0, 192.0, 7.0, 34.0, 3.0),
            ItemSpec("花椰菜與地瓜", "1份", 150.0, 110.0, 3.5, 22.0, 1.0)
        )),
        MealSpec("酪梨水波蛋吐司", listOf(ItemSpec("酸種吐司酪梨與蛋", "1份", 190.0, 390.0, 13.0, 29.0, 25.0))),
        MealSpec("凱撒雞肉沙拉", listOf(ItemSpec("蘿蔓烤雞起司與凱撒醬", "1盤", 280.0, 420.0, 29.0, 16.0, 26.0))),
        MealSpec("瑪格麗特披薩", listOf(ItemSpec("薄皮披薩2片", "2片", 220.0, 540.0, 22.0, 66.0, 20.0))),
        MealSpec("雙層起司牛肉堡", listOf(ItemSpec("麵包牛肉排起司醬料", "1顆", 230.0, 620.0, 32.0, 42.0, 36.0))),
        MealSpec("青醬蛤蜊義大利麵", listOf(ItemSpec("麵條青醬與蛤蜊", "1盤", 340.0, 590.0, 22.0, 68.0, 26.0, iodineMcg = 32.0))),
        MealSpec("奶油培根義大利麵", listOf(ItemSpec("麵條鮮奶油培根起司", "1盤", 350.0, 780.0, 25.0, 72.0, 43.0))),
        MealSpec("板腱牛排佐時蔬", listOf(ItemSpec("煎牛排", "200g", 200.0, 410.0, 46.0, 0.0, 24.0), ItemSpec("烤蔬菜", "150g", 150.0, 110.0, 3.0, 12.0, 6.0))),
        MealSpec("希臘優格莓果碗", listOf(ItemSpec("無糖希臘優格與莓果堅果", "1碗", 240.0, 260.0, 20.0, 20.0, 11.0))),
        MealSpec("燕麥香蕉奇亞籽粥", listOf(ItemSpec("熟燕麥牛奶香蕉", "1碗", 340.0, 320.0, 11.0, 52.0, 8.0))),
        MealSpec("地中海鷹嘴豆碗", listOf(ItemSpec("鷹嘴豆番茄小黃瓜橄欖油", "1碗", 300.0, 380.0, 13.0, 44.0, 17.0))),
        MealSpec("鮪魚全麥潛艇堡", listOf(ItemSpec("潛艇堡含鮪魚沙拉蔬菜", "1份", 240.0, 430.0, 24.0, 48.0, 15.0))),
        MealSpec("烤地瓜佐無糖豆漿", listOf(ItemSpec("烤紅心地瓜", "200g", 200.0, 210.0, 3.0, 49.0, 0.4), ItemSpec("豆漿", "300ml", 300.0, 100.0, 10.0, 4.0, 5.0))),
        MealSpec("總匯三明治", listOf(ItemSpec("吐司雞肉火腿蛋與美乃滋", "1份", 220.0, 510.0, 24.0, 46.0, 25.0))),

        // === Drinks, Desserts & Snacks (12) ===
        MealSpec("珍珠奶茶半糖", listOf(ItemSpec("奶茶與粉圓", "1大杯", 650.0, 460.0, 4.0, 74.0, 16.0))),
        MealSpec("冰拿鐵中杯", listOf(ItemSpec("濃縮咖啡與鮮奶", "1杯", 360.0, 150.0, 8.0, 12.0, 8.0))),
        MealSpec("美式黑咖啡", listOf(ItemSpec("黑咖啡", "1杯", 240.0, 5.0, 0.3, 0.5, 0.0))),
        MealSpec("無糖濃豆漿", listOf(ItemSpec("豆漿", "400ml", 400.0, 160.0, 16.0, 6.0, 8.0))),
        MealSpec("木瓜牛奶", listOf(ItemSpec("木瓜牛奶微糖", "500ml", 500.0, 290.0, 10.0, 42.0, 9.0))),
        MealSpec("芒果冰沙", listOf(ItemSpec("芒果鮮奶冰塊", "450ml", 450.0, 260.0, 4.0, 56.0, 2.0))),
        MealSpec("提拉米蘇", listOf(ItemSpec("提拉米蘇蛋糕", "1塊", 120.0, 360.0, 6.0, 32.0, 23.0))),
        MealSpec("重乳酪起司蛋糕", listOf(ItemSpec("起司蛋糕", "1片", 110.0, 380.0, 7.0, 28.0, 27.0))),
        MealSpec("香蕉1根", listOf(ItemSpec("去皮香蕉", "1根", 115.0, 105.0, 1.3, 27.0, 0.4))),
        MealSpec("綜合堅果隨身包", listOf(ItemSpec("杏仁核桃腰果", "1包", 30.0, 185.0, 6.0, 6.0, 16.0))),
        MealSpec("水煮蛋2顆", listOf(ItemSpec("去殼雞蛋", "2顆", 100.0, 155.0, 13.0, 1.1, 11.0))),
        MealSpec("乳清蛋白飲", listOf(ItemSpec("乳清粉沖泡水", "1杯", 330.0, 130.0, 24.0, 3.0, 2.0))),

        // === Extreme & Edge Cases (14) ===
        MealSpec("橄欖油1大匙", listOf(ItemSpec("初榨橄欖油", "1大匙", 14.0, 119.0, 0.0, 0.0, 13.5))),
        MealSpec("魚油1茶匙", listOf(ItemSpec("深海魚油", "1茶匙", 5.0, 45.0, 0.0, 0.0, 5.0, omega3G = 1.5))),
        MealSpec("無鹽奶油10克", listOf(ItemSpec("奶油", "1小塊", 10.0, 72.0, 0.1, 0.0, 8.1))),
        MealSpec("白砂糖10克", listOf(ItemSpec("蔗糖", "2茶匙", 10.0, 40.0, 0.0, 10.0, 0.0))),
        MealSpec("純蜂蜜15克", listOf(ItemSpec("蜂蜜", "1匙", 15.0, 46.0, 0.0, 12.3, 0.0))),
        MealSpec("薄鹽醬油1大匙", listOf(ItemSpec("醬油", "15ml", 15.0, 10.0, 1.3, 0.8, 0.0, sodiumMg = 700.0))),
        MealSpec("調味海苔1小包", listOf(ItemSpec("海苔片", "1包", 5.0, 22.0, 1.8, 1.5, 1.0, iodineMcg = 120.0))),
        MealSpec("無糖花生醬2大匙", listOf(ItemSpec("花生醬", "2大匙", 32.0, 190.0, 8.0, 6.0, 16.0))),
        MealSpec("濃縮乳清粉1匙", listOf(ItemSpec("蛋白粉", "1匙", 32.0, 125.0, 24.0, 3.0, 2.0))),
        MealSpec("蔬菜清湯1碗", listOf(ItemSpec("清湯", "1碗", 300.0, 35.0, 1.5, 5.0, 0.8))),
        MealSpec("零卡可樂1罐", listOf(ItemSpec("無糖碳酸飲料", "1罐", 355.0, 0.0, 0.0, 0.0, 0.0)), expectZeroNutrients = true),
        MealSpec("雙人麻辣火鍋", listOf(
            ItemSpec("牛五花肉片", "2盤", 360.0, 1180.0, 58.0, 0.0, 104.0),
            ItemSpec("豬梅花肉片", "1盤", 200.0, 520.0, 36.0, 0.0, 42.0),
            ItemSpec("蔬菜菇類拼盤", "1大盤", 550.0, 180.0, 12.0, 28.0, 2.0),
            ItemSpec("丸餃與王子麵", "1份", 280.0, 740.0, 22.0, 86.0, 34.0),
            ItemSpec("麻辣高湯", "2碗", 800.0, 880.0, 8.0, 14.0, 88.0, sodiumMg = 3800.0)
        )),
        MealSpec("魚油軟膠囊1顆", listOf(ItemSpec("魚油膠囊", "1顆", 1.4, 10.0, 0.0, 0.0, 1.0, omega3G = 0.6))),
        MealSpec("純文字未估算餐點", listOf(ItemSpec("巷口小吃", "1份", 0.0, 0.0, 0.0, 0.0, 0.0)), expectZeroNutrients = true)
    )

    @Test
    fun `exactly 100 meals defined`() {
        assertEquals("Test dataset must contain exactly 100 meals", 100, hundredMeals.size)
    }

    @Test
    fun `all 100 meals pass physical sanity, slider scaling, zero drift, and JSON round-trip`() {
        val multipliers = listOf(0.2, 0.5, 0.75, 1.0, 1.25, 1.5, 2.0, 2.5)

        hundredMeals.forEachIndexed { idx, spec ->
            val label = "#${idx + 1} ${spec.name}"
            val draft = spec.toDraft()
            val baseWeight = NutritionCalculator.sumItemBaseWeights(draft.items)
            val baseTotal = NutritionCalculator.sumItems(draft.items)

            // 1. Healthy baseline meals must NOT be flagged invalid by sanitizeDraftWeights
            val (sanitized, wasFlagged) = NutritionCalculator.sanitizeDraftWeights(draft)
            assertFalse("$label: valid baseline meal was wrongly flagged invalid", wasFlagged)
            assertEquals("$label: sanitized weight mismatch", baseWeight, NutritionCalculator.sumItemWeights(sanitized.items), 0.01)

            // 2. JSON round-trip preserves exact weights and nutrients
            val encoded = NutritionJsonCodec.itemsToJson(draft.items)
            val decoded = NutritionJsonCodec.itemsFromJson(encoded)
            assertEquals("$label: JSON item count mismatch", draft.items.size, decoded.size)
            assertEquals("$label: JSON round-trip weight mismatch", baseWeight, NutritionCalculator.sumItemWeights(decoded), 0.01)
            assertEquals("$label: JSON round-trip kcal mismatch", baseTotal.caloriesKcal, NutritionCalculator.sumItems(decoded).caloriesKcal, 0.01)

            if (!spec.expectZeroNutrients && baseTotal.caloriesKcal > 20.0) {
                // 3. Corrupted tiny weights (like the user's 5g Korean Army Stew bug) MUST be caught!
                val corruptedItems = draft.items.map { item ->
                    val tinyW = (5.0 / draft.items.size).coerceAtMost(0.9)
                    item.copy(weightG = tinyW, baseWeightG = tinyW)
                }
                val corruptedSum = NutritionCalculator.sumItems(corruptedItems)
                val mealMin = NutritionCalculator.physicalMinWeightG(corruptedSum)
                if (mealMin > 10.0) {
                    val (repaired, repairedFlag) = NutritionCalculator.sanitizeDraftWeights(draft.copy(items = corruptedItems))
                    assertTrue("$label: corrupted tiny weight was NOT caught! (min=$mealMin)", repairedFlag)
                    assertEquals("$label: corrupted meal baseWeight must reset to 0", 0.0, NutritionCalculator.sumItemBaseWeights(repaired.items), 0.001)

                    // MealEntry.totalWeightG must hide corrupted tiny weight
                    val badEntry = MealEntry(
                        dateKey = "2026-12-31",
                        mealType = MealType.LUNCH,
                        title = spec.name,
                        items = corruptedItems,
                        totalNutrients = corruptedSum
                    )
                    assertEquals("$label: MealEntry.totalWeightG leaked corrupted weight!", 0.0, badEntry.totalWeightG, 0.001)

                    // assignBaselineWeights with impossible AI estimate (1g) must clamp >= physical minimum
                    val clampedDraft = NutritionCalculator.assignBaselineWeights(draft, draft.items.map { 1.0 })
                    clampedDraft.items.forEach { item ->
                        val minW = NutritionCalculator.physicalMinWeightG(item.nutrients)
                        assertTrue("$label/${item.name}: clamped weight ${item.weightG} < min $minW", item.weightG + 0.01 >= minW)
                    }

                    // setUniformBaselineWeight fed 5g must NEVER produce weight < meal physical min
                    val forcedBaseline = NutritionCalculator.setUniformBaselineWeight(repaired, 5.0)
                    val requiredMin = NutritionCalculator.minimumMealWeightG(forcedBaseline.items)
                    assertTrue(
                        "$label: setUniformBaselineWeight(5g) gave ${NutritionCalculator.sumItemWeights(forcedBaseline.items)} < $requiredMin",
                        NutritionCalculator.sumItemWeights(forcedBaseline.items) + 0.05 >= requiredMin
                    )
                }
            }

            // 4. Slider scaling sweep across 0.2x -> 2.5x must scale proportionally & preserve physical validity
            if (baseWeight > 0.0) {
                multipliers.forEach { m ->
                    val scaled = NutritionCalculator.scaleDraftToTotalWeight(draft, baseWeight * m)
                    val scaledWeight = NutritionCalculator.sumItemWeights(scaled.items)
                    val scaledTotal = NutritionCalculator.sumItems(scaled.items)

                    assertEquals("$label @ ${m}x weight", baseWeight * m, scaledWeight, 0.1)
                    assertEquals("$label @ ${m}x kcal", baseTotal.caloriesKcal * m, scaledTotal.caloriesKcal, 0.5)
                    assertEquals("$label @ ${m}x protein", baseTotal.proteinG * m, scaledTotal.proteinG, 0.2)
                    assertEquals("$label @ ${m}x carbs", baseTotal.carbsG * m, scaledTotal.carbsG, 0.2)
                    assertEquals("$label @ ${m}x fat", baseTotal.fatG * m, scaledTotal.fatG, 0.2)
                    assertEquals("$label @ ${m}x iodine", baseTotal.iodineMcg * m, scaledTotal.iodineMcg, 0.2)
                    assertEquals("$label @ ${m}x copper", baseTotal.copperMg * m, scaledTotal.copperMg, 0.05)
                    assertEquals("$label @ ${m}x arsenic", baseTotal.arsenicMcg * m, scaledTotal.arsenicMcg, 0.05)
                    assertEquals("$label @ ${m}x omega3", baseTotal.omega3G * m, scaledTotal.omega3G, 0.05)

                    // No NaN / Infinity / negative values
                    assertFalse("$label @ ${m}x NaN kcal", scaledTotal.caloriesKcal.isNaN() || scaledTotal.caloriesKcal.isInfinite())
                    assertTrue("$label @ ${m}x negative kcal", scaledTotal.caloriesKcal >= 0.0)

                    // Physical validity must hold at EVERY slider position
                    scaled.items.forEach { item ->
                        assertFalse(
                            "$label/${item.name} @ ${m}x violated physics: w=${item.weightG}, P=${item.nutrients.proteinG}, C=${item.nutrients.carbsG}, F=${item.nutrients.fatG}",
                            NutritionCalculator.isItemWeightPhysicallyInvalid(item)
                        )
                    }
                }

                // 5. Repeated back-and-forth slider drags must have ZERO drift returning to 1.0x
                var cursor = draft
                listOf(0.2, 2.5, 0.35, 1.8, 0.55, 1.0).forEach { m ->
                    cursor = NutritionCalculator.scaleDraftToTotalWeight(cursor, baseWeight * m)
                }
                assertEquals("$label drift check weight", baseWeight, NutritionCalculator.sumItemWeights(cursor.items), 0.01)
                assertEquals("$label drift check kcal", baseTotal.caloriesKcal, NutritionCalculator.sumItems(cursor.items).caloriesKcal, 0.05)
            }
        }
    }

    @Test
    fun `all 100 meals handle quick adjustments combined with slider scaling safely`() {
        val adjLessOil = QUICK_ADJUSTMENTS.first { it.id == "less_oil" }
        val adjFishOil = QUICK_ADJUSTMENTS.first { it.id == "fish_oil" }
        val adjOliveOil = QUICK_ADJUSTMENTS.first { it.id == "olive_oil" }
        val adjScale15 = QUICK_ADJUSTMENTS.first { it.id == "scale_15" }

        hundredMeals.forEachIndexed { idx, spec ->
            val label = "#${idx + 1} ${spec.name}"
            val draft = spec.toDraft()
            val after1 = NutritionCalculator.applyQuickAdjustment(draft, adjLessOil)
            val after2 = NutritionCalculator.applyQuickAdjustment(after1, adjFishOil)
            val afterOlive = NutritionCalculator.applyQuickAdjustment(after2, adjOliveOil)
            val (_, falselyFlagged) = NutritionCalculator.sanitizeDraftWeights(afterOlive)
            assertFalse("$label quickAdj+oils falsely flagged invalid weight", falselyFlagged)

            val after3 = NutritionCalculator.applyQuickAdjustment(afterOlive, adjScale15)

            val totalAfter = NutritionCalculator.sumItems(after3.items)
            assertFalse("$label quickAdj produced NaN", totalAfter.caloriesKcal.isNaN())
            assertTrue("$label quickAdj produced negative kcal: ${totalAfter.caloriesKcal}", totalAfter.caloriesKcal >= -0.01)
            assertTrue("$label quickAdj produced negative sodium", totalAfter.sodiumMg >= -0.01)

            val baseW = NutritionCalculator.sumItemBaseWeights(after3.items)
            if (baseW > 0.0) {
                val rescaled = NutritionCalculator.scaleDraftToTotalWeight(after3, baseW * 0.5)
                val rescaledTotal = NutritionCalculator.sumItems(rescaled.items)
                assertFalse("$label quickAdj+rescale NaN", rescaledTotal.caloriesKcal.isNaN())
                assertTrue("$label quickAdj+rescale negative kcal", rescaledTotal.caloriesKcal >= -0.01)
            }

            // MealEntry totalWeightG must remain visible after adding fish oil + olive oil to valid meals
            if (!spec.expectZeroNutrients) {
                val entry = MealEntry(
                    dateKey = "2026-12-31",
                    mealType = MealType.LUNCH,
                    title = spec.name,
                    items = afterOlive.items,
                    totalNutrients = NutritionCalculator.sumItems(afterOlive.items)
                )
                assertTrue("$label MealEntry.totalWeightG should stay > 0 after adding oils", entry.totalWeightG > 0.0)
            }
        }
    }

    @Test
    fun `legacy JSON recovery parses portion grams and rejects corrupted 5g Korean army stew`() {
        // Legacy meal without weightG field, portion contains "(350g)"
        val legacyArr = JSONArray().apply {
            put(JSONObject().apply {
                put("name", "越南牛肉河粉")
                put("portion", "1碗 (350g)")
                put("nutrients", NutritionJsonCodec.nutrientsToJson(
                    Nutrients(caloriesKcal = 450.0, proteinG = 28.0, carbsG = 58.0, fatG = 10.0)
                ))
            })
        }
        val recovered = NutritionJsonCodec.itemsFromJson(legacyArr.toString())
        assertEquals(350.0, recovered.first().weightG, 0.01)

        // Exact corrupted record from user screenshot: 韓式部隊鍋 1260 kcal stored as 5g / 0.8g
        val brokenArr = JSONArray().apply {
            put(JSONObject().apply {
                put("name", "辛拉麵/泡麵")
                put("portion", "1包")
                put("weightG", 0.8)
                put("baseWeightG", 0.8)
                put("nutrients", NutritionJsonCodec.nutrientsToJson(
                    Nutrients(caloriesKcal = 500.0, proteinG = 10.0, carbsG = 70.0, fatG = 19.0)
                ))
            })
        }
        val sanitized = NutritionJsonCodec.itemsFromJson(brokenArr.toString())
        assertEquals("Corrupted 0.8g must be invalidated to 0.0", 0.0, sanitized.first().weightG, 0.001)
        assertEquals("Corrupted baseWeightG must be invalidated to 0.0", 0.0, sanitized.first().baseWeightG, 0.001)
    }

    @Test
    fun `per-item weight edits and manual nutrient edits remain independent across 100 meals`() {
        hundredMeals.filter { it.items.size >= 2 }.forEach { spec ->
            val draft = spec.toDraft()
            val first = draft.items[0]
            val second = draft.items[1]
            val halvedFirst = first.scaledToWeight(first.weightG * 0.5)
            assertEquals(first.nutrients.caloriesKcal * 0.5, halvedFirst.nutrients.caloriesKcal, 0.2)
            assertEquals(first.weightG * 0.5, halvedFirst.weightG, 0.05)

            // Manual macro edit resets baseline at current weight
            val editedFirst = halvedFirst.withEditedNutrients(halvedFirst.nutrients.copy(proteinG = 42.0))
            assertEquals(42.0, editedFirst.baseNutrients!!.proteinG, 0.01)
            val doubledAgain = editedFirst.scaledToWeight(editedFirst.weightG * 2.0)
            assertEquals(84.0, doubledAgain.nutrients.proteinG, 0.1)

            // Sibling item untouched
            assertTrue(abs(second.weightG - draft.items[1].weightG) < 0.001)
        }
    }
}
