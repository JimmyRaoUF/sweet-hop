package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

/**
 * Cleanly separated customer orders & 5 themed 3-room Rube Goldberg bakery factory levels.
 * Each level is a 7-to-9-step production line where raw dough is baked, frosted, and decorated
 * right inside the obstacle course before zipping back up to the storefront!
 */
object LevelData {

    val CustomerOrders: List<OrderDef> = listOf(
        OrderDef(
            customer = CustomerType.PIGLET,
            character = CharacterType.DONUT,
            frosting = FrostingColor.LAVENDER,
            topping = ToppingType.PURPLE_SPRINKLES,
            levelIndex = 0
        ),
        OrderDef(
            customer = CustomerType.BUNNY,
            character = CharacterType.CUPCAKE,
            frosting = FrostingColor.STRAWBERRY,
            topping = ToppingType.STRAWBERRY,
            levelIndex = 1
        ),
        OrderDef(
            customer = CustomerType.BEAR,
            character = CharacterType.GINGERBREAD,
            frosting = FrostingColor.CHOCOLATE,
            topping = ToppingType.STAR_CANDY,
            levelIndex = 2
        ),
        OrderDef(
            customer = CustomerType.FOX,
            character = CharacterType.DONUT,
            frosting = FrostingColor.STAR_GLAZE,
            topping = ToppingType.WHIPPED_CREAM,
            levelIndex = 3
        ),
        OrderDef(
            customer = CustomerType.PIGLET,
            character = CharacterType.CUPCAKE,
            frosting = FrostingColor.LAVENDER,
            topping = ToppingType.STAR_CANDY,
            levelIndex = 4
        )
    )

    val Levels: List<LevelDef> = listOf(
        levelOnePatisserie(),
        levelTwoGardenKitchen(),
        levelThreeGingerbreadWorkshop(),
        levelFourSpaceChocolate(),
        levelFiveRoyalBakery()
    )

    // LEVEL 1: Cozy Mint & Lavender Patisserie
    // Conveyor -> Oven -> Trampoline -> Pipe 1 -> Purple Frosting Press -> Gate -> Elevator -> Pipe 2 -> Sprinkle Carousel -> Delivery Pipe
    private fun levelOnePatisserie(): LevelDef = LevelDef(
        index = 1,
        title = "Mint Patisserie",
        theme = LevelTheme.PATISSERIE,
        rooms = listOf(
            RoomBackgroundDef(0f, 1190f, Color(0xFFFFF5E8), Color(0xFFE7F9F2), 1),
            RoomBackgroundDef(1190f, 2410f, Color(0xFFF3ECFF), Color(0xFFE6DAFC), 2),
            RoomBackgroundDef(2410f, 3600f, Color(0xFFEAFBF5), Color(0xFFF9EEFF), 3)
        ),
        spawnX = 125f,
        spawnY = 760f,
        entryChuteX = 125f,
        entryChuteTopY = 470f,
        platforms = listOf(
            PlatformDef("l1_p1", 35f, 880f, 175f, isMintCounter = true),
            PlatformDef("l1_p2", 455f, 880f, 615f, isMintCounter = true),
            PlatformDef("l1_p3", 1260f, 760f, 710f, isMintCounter = false),
            PlatformDef("l1_p4", 2160f, 650f, 140f, isMintCounter = false),
            PlatformDef("l1_p5", 2485f, 940f, 700f, isMintCounter = true),
            PlatformDef("l1_p6", 3330f, 860f, 250f, isMintCounter = true)
        ),
        conveyors = listOf(
            ConveyorDef("l1_c1", x = 205f, y = 880f, width = 255f, speed = 195f, startsRight = true)
        ),
        stations = listOf(
            StationDef("l1_oven", x = 620f, topY = 685f, floorY = 880f, type = StationType.OVEN),
            StationDef("l1_press", x = 1480f, topY = 470f, floorY = 760f, type = StationType.FROSTING_PRESS, frostingColor = FrostingColor.LAVENDER),
            StationDef("l1_carousel", x = 2790f, topY = 650f, floorY = 940f, type = StationType.TOPPING_CAROUSEL, toppingType = ToppingType.PURPLE_SPRINKLES)
        ),
        trampolines = listOf(
            TrampolineDef("l1_tr1", x = 830f, y = 854f, width = 135f, launchVx = 240f, launchVy = -430f)
        ),
        buttons = listOf(
            ButtonDef("l1_btn", centerX = 1710f, centerY = 635f, targetId = "l1_gate", targetType = ToggleTargetType.GATE, wirePoints = listOf(1710f to 635f, 1710f to 525f, 1858f to 525f, 1858f to 590f))
        ),
        gates = listOf(
            GateDef("l1_gate", x = 1840f, baseY = 760f, isAirlock = true)
        ),
        elevators = listOf(
            ElevatorDef("l1_el1", x = 1970f, width = 190f, bottomY = 760f, topY = 650f, startAtTop = false)
        ),
        springPlungers = listOf(
            SpringPlungerDef("l1_sp1", x = 3070f, y = 912f, width = 112f, launchVx = 270f, launchVy = -530f)
        ),
        vacuumPipes = listOf(
            VacuumPipeDef("l1_p_12", listOf(Offset(1015f, 775f), Offset(1165f, 755f), Offset(1210f, 650f), Offset(1330f, 655f)), exitVx = 165f, exitVy = -80f, targetRoomIndex = 2),
            VacuumPipeDef("l1_p_23", listOf(Offset(2245f, 600f), Offset(2395f, 610f), Offset(2430f, 845f), Offset(2560f, 860f)), exitVx = 165f, exitVy = -80f, targetRoomIndex = 3),
            VacuumPipeDef("l1_p_shop", listOf(Offset(3470f, 810f), Offset(3525f, 640f), Offset(3435f, 380f), Offset(3435f, 110f)), isShopDelivery = true, travelDuration = 1.25f, targetRoomIndex = 4)
        ),
        stars = listOf(
            StarDef("l1_s1", x = 330f, y = 785f),
            StarDef("l1_s2", x = 1630f, y = 605f),
            StarDef("l1_s3", x = 3240f, y = 685f)
        )
    )

    // LEVEL 2: Yummy Bunny Garden Kitchen
    // Pastel spring garden, Oven + Cookie Seesaw -> Pipe 1 -> Ferris Wheel Lift + Berry Frosting Press -> Pipe 2 -> Berry Carousel + Reversible Belt -> Shop Pipe
    private fun levelTwoGardenKitchen(): LevelDef = LevelDef(
        index = 2,
        title = "Bunny Garden",
        theme = LevelTheme.GARDEN,
        rooms = listOf(
            RoomBackgroundDef(0f, 1190f, Color(0xFFF0FFF5), Color(0xFFFFF4DC), 1),
            RoomBackgroundDef(1190f, 2410f, Color(0xFFFFF2F7), Color(0xFFE7FAF2), 2),
            RoomBackgroundDef(2410f, 3600f, Color(0xFFE8FAEE), Color(0xFFFFF2E8), 3)
        ),
        spawnX = 120f,
        spawnY = 760f,
        entryChuteX = 120f,
        entryChuteTopY = 470f,
        platforms = listOf(
            PlatformDef("l2_p1", 35f, 880f, 440f, isMintCounter = true),
            PlatformDef("l2_p2", 790f, 940f, 285f, isMintCounter = true),
            PlatformDef("l2_p3", 1260f, 980f, 265f, isMintCounter = true),
            PlatformDef("l2_p4", 1685f, 700f, 595f, isMintCounter = false),
            PlatformDef("l2_p5", 2485f, 860f, 520f, isMintCounter = true),
            PlatformDef("l2_p6", 3295f, 880f, 285f, isMintCounter = true)
        ),
        conveyors = listOf(
            ConveyorDef("l2_c1", x = 3000f, y = 860f, width = 300f, speed = 200f, startsRight = true)
        ),
        seesaws = listOf(
            SeesawDef("l2_ss1", pivotX = 635f, pivotY = 910f, halfLength = 155f, maxAngleDeg = 14f, initialTiltRight = true)
        ),
        ferrisWheels = listOf(
            FerrisWheelDef("l2_fw1", centerX = 1560f, centerY = 840f, radius = 135f, angularSpeed = 0.78f)
        ),
        stations = listOf(
            StationDef("l2_oven", x = 290f, topY = 685f, floorY = 880f, type = StationType.OVEN),
            StationDef("l2_press", x = 1915f, topY = 410f, floorY = 700f, type = StationType.FROSTING_PRESS, frostingColor = FrostingColor.STRAWBERRY),
            StationDef("l2_carousel", x = 2765f, topY = 570f, floorY = 860f, type = StationType.TOPPING_CAROUSEL, toppingType = ToppingType.STRAWBERRY)
        ),
        trampolines = listOf(
            TrampolineDef("l2_safe", x = 490f, y = 1040f, width = 285f, launchVx = 240f, launchVy = -620f, isMarshmallowCushion = true)
        ),
        vacuumPipes = listOf(
            VacuumPipeDef("l2_p_12", listOf(Offset(1015f, 890f), Offset(1155f, 890f), Offset(1210f, 900f), Offset(1330f, 905f)), exitVx = 165f, exitVy = -80f, targetRoomIndex = 2),
            VacuumPipeDef("l2_p_23", listOf(Offset(2225f, 650f), Offset(2385f, 650f), Offset(2420f, 775f), Offset(2555f, 785f)), exitVx = 165f, exitVy = -80f, targetRoomIndex = 3),
            VacuumPipeDef("l2_p_shop", listOf(Offset(3470f, 830f), Offset(3525f, 640f), Offset(3435f, 380f), Offset(3435f, 110f)), isShopDelivery = true, travelDuration = 1.25f, targetRoomIndex = 4)
        ),
        stars = listOf(
            StarDef("l2_s1", x = 635f, y = 805f),
            StarDef("l2_s2", x = 1560f, y = 665f),
            StarDef("l2_s3", x = 3150f, y = 760f)
        )
    )

    // LEVEL 3: Festive Gingerbread Workshop
    // Candy-cane pipes! Reversible Belt -> Oven -> Trampoline -> Pipe 1 -> Crane Claw -> Chocolate Frosting Press -> Airlock Gate -> Pipe 2 -> Star Candy Carousel -> Cookie Seesaw -> Candy-Cane Delivery Tube
    private fun levelThreeGingerbreadWorkshop(): LevelDef = LevelDef(
        index = 3,
        title = "Cookie Workshop",
        theme = LevelTheme.GINGERBREAD,
        rooms = listOf(
            RoomBackgroundDef(0f, 1190f, Color(0xFFFFEFE6), Color(0xFFFFE0D6), 1),
            RoomBackgroundDef(1190f, 2410f, Color(0xFFFFF5EE), Color(0xFFE7F6F0), 2),
            RoomBackgroundDef(2410f, 3600f, Color(0xFFFFEAEF), Color(0xFFFFF4E3), 3)
        ),
        spawnX = 125f,
        spawnY = 760f,
        entryChuteX = 125f,
        entryChuteTopY = 470f,
        platforms = listOf(
            PlatformDef("l3_p1", 35f, 880f, 175f, isMintCounter = true),
            PlatformDef("l3_p2", 455f, 880f, 615f, isMintCounter = true),
            PlatformDef("l3_p3", 1260f, 940f, 260f, isMintCounter = false),
            PlatformDef("l3_p4", 1675f, 920f, 605f, isMintCounter = false),
            PlatformDef("l3_p5", 2485f, 880f, 450f, isMintCounter = true),
            PlatformDef("l3_p6", 3260f, 940f, 320f, isMintCounter = true)
        ),
        conveyors = listOf(
            ConveyorDef("l3_c1", x = 205f, y = 880f, width = 255f, speed = 200f, startsRight = true)
        ),
        cranes = listOf(
            CraneDef("l3_cr1", railMinX = 1480f, railMaxX = 1860f, railY = 490f, cableLength = 160f, speed = 138f, grabRadius = 96f)
        ),
        trampolines = listOf(
            TrampolineDef("l3_tr1", x = 830f, y = 854f, width = 130f, launchVx = 230f, launchVy = -410f),
            TrampolineDef("l3_tr2", x = 1380f, y = 914f, width = 130f, launchVx = 175f, launchVy = -685f),
            TrampolineDef("l3_safe", x = 1525f, y = 975f, width = 145f, launchVx = 135f, launchVy = -715f, isMarshmallowCushion = true)
        ),
        seesaws = listOf(
            SeesawDef("l3_ss1", pivotX = 3100f, pivotY = 910f, halfLength = 165f, maxAngleDeg = 14f, initialTiltRight = true)
        ),
        buttons = listOf(
            ButtonDef("l3_btn", centerX = 2040f, centerY = 795f, targetId = "l3_gate", targetType = ToggleTargetType.GATE, wirePoints = listOf(2040f to 795f, 2040f to 680f, 2158f to 680f, 2158f to 745f))
        ),
        gates = listOf(
            GateDef("l3_gate", x = 2140f, baseY = 920f, isAirlock = true)
        ),
        stations = listOf(
            StationDef("l3_oven", x = 620f, topY = 685f, floorY = 880f, type = StationType.OVEN),
            StationDef("l3_press", x = 1850f, topY = 630f, floorY = 920f, type = StationType.FROSTING_PRESS, frostingColor = FrostingColor.CHOCOLATE),
            StationDef("l3_carousel", x = 2720f, topY = 590f, floorY = 880f, type = StationType.TOPPING_CAROUSEL, toppingType = ToppingType.STAR_CANDY)
        ),
        vacuumPipes = listOf(
            VacuumPipeDef("l3_p_12", listOf(Offset(1015f, 775f), Offset(1155f, 795f), Offset(1210f, 860f), Offset(1330f, 865f)), isCandyCane = true, exitVx = 165f, exitVy = -80f, targetRoomIndex = 2),
            VacuumPipeDef("l3_p_23", listOf(Offset(2230f, 870f), Offset(2390f, 850f), Offset(2420f, 790f), Offset(2555f, 800f)), isCandyCane = true, exitVx = 165f, exitVy = -80f, targetRoomIndex = 3),
            VacuumPipeDef("l3_p_shop", listOf(Offset(3470f, 890f), Offset(3525f, 650f), Offset(3435f, 380f), Offset(3435f, 110f)), isCandyCane = true, isShopDelivery = true, travelDuration = 1.25f, targetRoomIndex = 4)
        ),
        stars = listOf(
            StarDef("l3_s1", x = 490f, y = 760f),
            StarDef("l3_s2", x = 1600f, y = 665f),
            StarDef("l3_s3", x = 3100f, y = 805f)
        )
    )

    // LEVEL 4: Space Chocolate Factory
    // Low-gravity float! Spring Plunger -> Oven -> Bubble Tube Pipe 1 -> Reversible Belt -> Star Glaze Press -> Trampoline -> Bubble Tube Pipe 2 -> Whipped Cream Carousel -> Elevator -> Bubble Shop Tube
    private fun levelFourSpaceChocolate(): LevelDef = LevelDef(
        index = 4,
        title = "Space Cocoa",
        theme = LevelTheme.SPACE,
        gravityScale = 0.72f,
        rooms = listOf(
            RoomBackgroundDef(0f, 1190f, Color(0xFFEDE8FF), Color(0xFFDAD1FA), 1),
            RoomBackgroundDef(1190f, 2410f, Color(0xFFE6ECFF), Color(0xFFD9CFFE), 2),
            RoomBackgroundDef(2410f, 3600f, Color(0xFFE8E2FF), Color(0xFFE1F2FF), 3)
        ),
        spawnX = 125f,
        spawnY = 820f,
        entryChuteX = 125f,
        entryChuteTopY = 530f,
        platforms = listOf(
            PlatformDef("l4_p1", 35f, 940f, 360f, isMintCounter = false),
            PlatformDef("l4_p2", 495f, 800f, 575f, isMintCounter = false),
            PlatformDef("l4_p3", 1260f, 920f, 200f, isMintCounter = false),
            PlatformDef("l4_p4", 1710f, 920f, 570f, isMintCounter = false),
            PlatformDef("l4_p5", 2485f, 960f, 515f, isMintCounter = false),
            PlatformDef("l4_p6", 3190f, 740f, 390f, isMintCounter = false)
        ),
        springPlungers = listOf(
            SpringPlungerDef("l4_sp1", x = 235f, y = 912f, width = 112f, launchVx = 265f, launchVy = -540f)
        ),
        conveyors = listOf(
            ConveyorDef("l4_c1", x = 1455f, y = 920f, width = 260f, speed = 205f, startsRight = true)
        ),
        elevators = listOf(
            ElevatorDef("l4_el1", x = 3000f, width = 190f, bottomY = 960f, topY = 740f, startAtTop = false)
        ),
        stations = listOf(
            StationDef("l4_oven", x = 760f, topY = 605f, floorY = 800f, type = StationType.OVEN),
            StationDef("l4_press", x = 1920f, topY = 630f, floorY = 920f, type = StationType.FROSTING_PRESS, frostingColor = FrostingColor.STAR_GLAZE),
            StationDef("l4_carousel", x = 2765f, topY = 670f, floorY = 960f, type = StationType.TOPPING_CAROUSEL, toppingType = ToppingType.WHIPPED_CREAM)
        ),
        trampolines = listOf(
            TrampolineDef("l4_tr1", x = 2095f, y = 894f, width = 120f, launchVx = 175f, launchVy = -350f)
        ),
        vacuumPipes = listOf(
            VacuumPipeDef("l4_p_12", listOf(Offset(1015f, 750f), Offset(1155f, 710f), Offset(1205f, 840f), Offset(1330f, 845f)), isBubbleTube = true, exitVx = 165f, exitVy = -70f, targetRoomIndex = 2),
            VacuumPipeDef("l4_p_23", listOf(Offset(2225f, 810f), Offset(2385f, 780f), Offset(2435f, 880f), Offset(2560f, 885f)), isBubbleTube = true, exitVx = 165f, exitVy = -70f, targetRoomIndex = 3),
            VacuumPipeDef("l4_p_shop", listOf(Offset(3470f, 690f), Offset(3525f, 520f), Offset(3435f, 310f), Offset(3435f, 110f)), isBubbleTube = true, isShopDelivery = true, travelDuration = 1.25f, targetRoomIndex = 4)
        ),
        stars = listOf(
            StarDef("l4_s1", x = 420f, y = 620f),
            StarDef("l4_s2", x = 1585f, y = 815f),
            StarDef("l4_s3", x = 3095f, y = 665f)
        )
    )

    // LEVEL 5: Grand Royal Purple Bakery
    // Conveyor -> Oven -> Ferris Wheel -> Pipe 1 -> Royal Purple Press -> Crane -> Sprinkle Carousel -> Pipe 2 -> Star Carousel -> Spring Plunger -> Giant Spiral Delivery Tube!
    private fun levelFiveRoyalBakery(): LevelDef = LevelDef(
        index = 5,
        title = "Royal Bakery",
        theme = LevelTheme.ROYAL,
        rooms = listOf(
            RoomBackgroundDef(0f, 1190f, Color(0xFFF6EEFF), Color(0xFFE7D3FF), 1),
            RoomBackgroundDef(1190f, 2410f, Color(0xFFEDE2FF), Color(0xFFFFF0FA), 2),
            RoomBackgroundDef(2410f, 3600f, Color(0xFFEADBFF), Color(0xFFE3FBF2), 3)
        ),
        spawnX = 115f,
        spawnY = 820f,
        entryChuteX = 115f,
        entryChuteTopY = 530f,
        platforms = listOf(
            PlatformDef("l5_p1", 35f, 940f, 145f, isMintCounter = false),
            PlatformDef("l5_p2", 425f, 940f, 300f, isMintCounter = false),
            PlatformDef("l5_p3", 860f, 670f, 210f, isMintCounter = false),
            PlatformDef("l5_p4", 1260f, 920f, 320f, isMintCounter = false),
            PlatformDef("l5_p5", 1740f, 920f, 540f, isMintCounter = false),
            PlatformDef("l5_p6", 2485f, 940f, 540f, isMintCounter = true),
            PlatformDef("l5_p7", 3220f, 840f, 360f, isMintCounter = false)
        ),
        conveyors = listOf(
            ConveyorDef("l5_c1", x = 175f, y = 940f, width = 255f, speed = 200f, startsRight = true)
        ),
        ferrisWheels = listOf(
            FerrisWheelDef("l5_fw1", centerX = 760f, centerY = 810f, radius = 135f, angularSpeed = 0.80f)
        ),
        cranes = listOf(
            CraneDef("l5_cr1", railMinX = 1525f, railMaxX = 1865f, railY = 500f, cableLength = 160f, speed = 138f, grabRadius = 96f)
        ),
        trampolines = listOf(
            TrampolineDef("l5_tr1", x = 1440f, y = 894f, width = 120f, launchVx = 175f, launchVy = -685f),
            TrampolineDef("l5_safe", x = 1585f, y = 965f, width = 145f, launchVx = 140f, launchVy = -715f, isMarshmallowCushion = true)
        ),
        springPlungers = listOf(
            SpringPlungerDef("l5_sp1", x = 2905f, y = 912f, width = 112f, launchVx = 290f, launchVy = -580f)
        ),
        stations = listOf(
            StationDef("l5_oven", x = 545f, topY = 745f, floorY = 940f, type = StationType.OVEN),
            StationDef("l5_press", x = 1355f, topY = 630f, floorY = 920f, type = StationType.FROSTING_PRESS, frostingColor = FrostingColor.LAVENDER),
            StationDef("l5_car1", x = 1985f, topY = 630f, floorY = 920f, type = StationType.TOPPING_CAROUSEL, toppingType = ToppingType.PURPLE_SPRINKLES),
            StationDef("l5_car2", x = 2710f, topY = 650f, floorY = 940f, type = StationType.TOPPING_CAROUSEL, toppingType = ToppingType.STAR_CANDY)
        ),
        vacuumPipes = listOf(
            VacuumPipeDef("l5_p_12", listOf(Offset(1015f, 620f), Offset(1155f, 635f), Offset(1205f, 835f), Offset(1330f, 845f)), exitVx = 165f, exitVy = -80f, targetRoomIndex = 2),
            VacuumPipeDef("l5_p_23", listOf(Offset(2225f, 870f), Offset(2385f, 870f), Offset(2420f, 860f), Offset(2555f, 865f)), exitVx = 165f, exitVy = -80f, targetRoomIndex = 3),
            // GIANT SPIRAL ROYAL DELIVERY TUBE!
            VacuumPipeDef(
                id = "l5_p_shop",
                controlPoints = listOf(
                    Offset(3475f, 790f),
                    Offset(3540f, 660f),
                    Offset(3310f, 590f),
                    Offset(3290f, 445f),
                    Offset(3520f, 385f),
                    Offset(3435f, 220f),
                    Offset(3435f, 105f)
                ),
                isShopDelivery = true,
                isBubbleTube = true,
                travelDuration = 1.65f,
                targetRoomIndex = 4
            )
        ),
        stars = listOf(
            StarDef("l5_s1", x = 760f, y = 635f),
            StarDef("l5_s2", x = 1650f, y = 665f),
            StarDef("l5_s3", x = 3100f, y = 685f)
        )
    )
}
