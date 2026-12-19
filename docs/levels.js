// Ported 1:1 from Sweet Hop Android (GameModels.kt & LevelData.kt)

const FACTORY_WORLD_WIDTH = 3600;
const FACTORY_WORLD_HEIGHT = 1400;
const STOREFRONT_WIDTH = 1280;
const STOREFRONT_HEIGHT = 720;
const CHARACTER_RADIUS = 38;
const FACTORY_CAMERA_ZOOM = 1.38;

const CHARACTER_TYPES = {
  GINGERBREAD: { id: "GINGERBREAD", name: "Cookie", color: "#D99C63", sprite: "pastry_gingerbread.png" },
  DONUT: { id: "DONUT", name: "Donut", color: "#A97CF5", sprite: "pastry_purple_donut.png" },
  PIGLET: { id: "PIGLET", name: "Piglet", color: "#FFA8C2", sprite: "pastry_pink_piglet.png" },
  CUPCAKE: { id: "CUPCAKE", name: "Cupcake", color: "#7BE0C3", sprite: "pastry_berry_cupcake.png" }
};
const CHARACTER_LIST = [
  CHARACTER_TYPES.GINGERBREAD,
  CHARACTER_TYPES.DONUT,
  CHARACTER_TYPES.PIGLET,
  CHARACTER_TYPES.CUPCAKE
];

const CUSTOMER_TYPES = {
  PIGLET: { id: "PIGLET", name: "Piglet", color: "#FFB2C8", sprite: "customer_piglet.png" },
  BUNNY: { id: "BUNNY", name: "Bunny", color: "#F3ECFF", sprite: "customer_bunny.png" },
  BEAR: { id: "BEAR", name: "Bear", color: "#D9A773", sprite: "customer_bear.png" },
  FOX: { id: "FOX", name: "Fox", color: "#FFA970", sprite: "customer_fox.png" }
};

const FROSTING_COLORS = {
  LAVENDER: { id: "LAVENDER", name: "Lavender", color: "#9C6BE8", dark: "#5D34A8", highlight: "#E0CCFF" },
  STRAWBERRY: { id: "STRAWBERRY", name: "Berry", color: "#FF86AA", dark: "#C2466F", highlight: "#FFD8E5" },
  CHOCOLATE: { id: "CHOCOLATE", name: "Cocoa", color: "#7A4832", dark: "#4A281A", highlight: "#B58064" },
  MINT: { id: "MINT", name: "Mint", color: "#63D6B8", dark: "#26826A", highlight: "#D2FAF0" },
  STAR_GLAZE: { id: "STAR_GLAZE", name: "Star Glaze", color: "#6E5AF7", dark: "#3A28A8", highlight: "#D6E4FF" },
  VANILLA: { id: "VANILLA", name: "Vanilla", color: "#FFF4DE", dark: "#D1B38A", highlight: "#FFFFFF" }
};

const TOPPING_TYPES = {
  PURPLE_SPRINKLES: { id: "PURPLE_SPRINKLES", name: "Sprinkles", color: "#A97CF5" },
  STRAWBERRY: { id: "STRAWBERRY", name: "Berry", color: "#EB4E5E" },
  STAR_CANDY: { id: "STAR_CANDY", name: "Star", color: "#FFCF40" },
  WHIPPED_CREAM: { id: "WHIPPED_CREAM", name: "Cream", color: "#FFFBFE" },
  ICING_DRIZZLE: { id: "ICING_DRIZZLE", name: "Icing", color: "#FFF0F6" }
};

const CUSTOMER_ORDERS = [
  { customer: "PIGLET", character: "DONUT", frosting: "LAVENDER", topping: "PURPLE_SPRINKLES", levelIndex: 0 },
  { customer: "BUNNY", character: "CUPCAKE", frosting: "STRAWBERRY", topping: "STRAWBERRY", levelIndex: 1 },
  { customer: "BEAR", character: "GINGERBREAD", frosting: "CHOCOLATE", topping: "STAR_CANDY", levelIndex: 2 },
  { customer: "FOX", character: "DONUT", frosting: "STAR_GLAZE", topping: "WHIPPED_CREAM", levelIndex: 3 },
  { customer: "PIGLET", character: "CUPCAKE", frosting: "LAVENDER", topping: "STAR_CANDY", levelIndex: 4 }
];

const LEVELS = [
  // LEVEL 1: Cozy Mint & Lavender Patisserie
  {
    index: 1,
    title: "Mint Patisserie",
    theme: "PATISSERIE",
    badgeColor: "#9C6BE8",
    backdrop: "bg_bakery_plum.jpg",
    bgm: "bgm_bakery.mp3",
    gravityScale: 1.0,
    spawnX: 125,
    spawnY: 760,
    entryChuteX: 125,
    entryChuteTopY: 470,
    minSafeY: 1350,
    platforms: [
      { id: "l1_p1", x: 35, y: 880, width: 175 },
      { id: "l1_p2", x: 455, y: 880, width: 615 },
      { id: "l1_p3", x: 1260, y: 760, width: 710 },
      { id: "l1_p4", x: 2160, y: 650, width: 140 },
      { id: "l1_p5", x: 2485, y: 940, width: 700 },
      { id: "l1_p6", x: 3330, y: 860, width: 250 }
    ],
    conveyors: [
      { id: "l1_c1", x: 205, y: 880, width: 255, height: 38, speed: 195, startsRight: true }
    ],
    stations: [
      { id: "l1_oven", x: 620, topY: 685, floorY: 880, type: "OVEN" },
      { id: "l1_press", x: 1480, topY: 470, floorY: 760, type: "FROSTING_PRESS", frostingColor: "LAVENDER" },
      { id: "l1_carousel", x: 2790, topY: 650, floorY: 940, type: "TOPPING_CAROUSEL", toppingType: "PURPLE_SPRINKLES" }
    ],
    trampolines: [
      { id: "l1_tr1", x: 830, y: 854, width: 135, launchVx: 240, launchVy: -430 }
    ],
    buttons: [
      { id: "l1_btn", centerX: 1710, centerY: 635, radius: 48, targetId: "l1_gate", wirePoints: [[1710, 635], [1710, 525], [1858, 525], [1858, 590]] }
    ],
    gates: [
      { id: "l1_gate", x: 1840, baseY: 760, width: 36, height: 165 }
    ],
    elevators: [
      { id: "l1_el1", x: 1970, width: 190, bottomY: 760, topY: 650, thickness: 32, startAtTop: false }
    ],
    springPlungers: [
      { id: "l1_sp1", x: 3070, y: 912, width: 112, launchVx: 270, launchVy: -530 }
    ],
    seesaws: [],
    ferrisWheels: [],
    cranes: [],
    vacuumPipes: [
      { id: "l1_p_12", points: [[1015, 775], [1165, 755], [1210, 650], [1330, 655]], exitVx: 165, exitVy: -80, duration: 1.05 },
      { id: "l1_p_23", points: [[2245, 600], [2395, 610], [2430, 845], [2560, 860]], exitVx: 165, exitVy: -80, duration: 1.05 },
      { id: "l1_p_shop", points: [[3470, 810], [3525, 640], [3435, 380], [3435, 110]], isShopDelivery: true, duration: 1.25 }
    ],
    stars: [
      { id: "l1_s1", x: 330, y: 785 },
      { id: "l1_s2", x: 1630, y: 605 },
      { id: "l1_s3", x: 3240, y: 685 }
    ]
  },

  // LEVEL 2: Yummy Bunny Garden Kitchen
  {
    index: 2,
    title: "Bunny Garden",
    theme: "GARDEN",
    badgeColor: "#63D6B8",
    backdrop: "bg_bunny_garden.jpg",
    bgm: "bgm_garden.mp3",
    gravityScale: 1.0,
    spawnX: 120,
    spawnY: 760,
    entryChuteX: 120,
    entryChuteTopY: 470,
    minSafeY: 1350,
    platforms: [
      { id: "l2_p1", x: 35, y: 880, width: 440 },
      { id: "l2_p2", x: 790, y: 940, width: 285 },
      { id: "l2_p3", x: 1260, y: 980, width: 265 },
      { id: "l2_p4", x: 1685, y: 700, width: 595 },
      { id: "l2_p5", x: 2485, y: 860, width: 520 },
      { id: "l2_p6", x: 3295, y: 880, width: 285 }
    ],
    conveyors: [
      { id: "l2_c1", x: 3000, y: 860, width: 300, height: 38, speed: 200, startsRight: true }
    ],
    seesaws: [
      { id: "l2_ss1", pivotX: 635, pivotY: 910, halfLength: 155, maxAngleDeg: 14, initialTiltRight: true }
    ],
    ferrisWheels: [
      { id: "l2_fw1", centerX: 1560, centerY: 840, radius: 135, angularSpeed: 0.78 }
    ],
    stations: [
      { id: "l2_oven", x: 290, topY: 685, floorY: 880, type: "OVEN" },
      { id: "l2_press", x: 1915, topY: 410, floorY: 700, type: "FROSTING_PRESS", frostingColor: "STRAWBERRY" },
      { id: "l2_carousel", x: 2765, topY: 570, floorY: 860, type: "TOPPING_CAROUSEL", toppingType: "STRAWBERRY" }
    ],
    trampolines: [
      { id: "l2_safe", x: 490, y: 1040, width: 285, launchVx: 240, launchVy: -620, isMarshmallowCushion: true }
    ],
    buttons: [],
    gates: [],
    elevators: [],
    springPlungers: [],
    cranes: [],
    vacuumPipes: [
      { id: "l2_p_12", points: [[1015, 890], [1155, 890], [1210, 900], [1330, 905]], exitVx: 165, exitVy: -80, duration: 1.05 },
      { id: "l2_p_23", points: [[2225, 650], [2385, 650], [2420, 775], [2555, 785]], exitVx: 165, exitVy: -80, duration: 1.05 },
      { id: "l2_p_shop", points: [[3470, 830], [3525, 640], [3435, 380], [3435, 110]], isShopDelivery: true, duration: 1.25 }
    ],
    stars: [
      { id: "l2_s1", x: 635, y: 805 },
      { id: "l2_s2", x: 1560, y: 665 },
      { id: "l2_s3", x: 3150, y: 760 }
    ]
  },

  // LEVEL 3: Festive Gingerbread Workshop
  {
    index: 3,
    title: "Cookie Workshop",
    theme: "GINGERBREAD",
    badgeColor: "#EB4E5E",
    backdrop: "bg_gingerbread_workshop.jpg",
    bgm: "bgm_gingerbread.mp3",
    gravityScale: 1.0,
    spawnX: 125,
    spawnY: 760,
    entryChuteX: 125,
    entryChuteTopY: 470,
    minSafeY: 1350,
    platforms: [
      { id: "l3_p1", x: 35, y: 880, width: 175 },
      { id: "l3_p2", x: 455, y: 880, width: 615 },
      { id: "l3_p3", x: 1260, y: 940, width: 260 },
      { id: "l3_p4", x: 1675, y: 920, width: 605 },
      { id: "l3_p5", x: 2485, y: 880, width: 450 },
      { id: "l3_p6", x: 3260, y: 940, width: 320 }
    ],
    conveyors: [
      { id: "l3_c1", x: 205, y: 880, width: 255, height: 38, speed: 200, startsRight: true }
    ],
    cranes: [
      { id: "l3_cr1", railMinX: 1480, railMaxX: 1860, railY: 490, cableLength: 160, speed: 138, grabRadius: 96 }
    ],
    trampolines: [
      { id: "l3_tr1", x: 830, y: 854, width: 130, launchVx: 230, launchVy: -410 },
      { id: "l3_tr2", x: 1380, y: 914, width: 130, launchVx: 175, launchVy: -685 },
      { id: "l3_safe", x: 1525, y: 975, width: 145, launchVx: 135, launchVy: -715, isMarshmallowCushion: true }
    ],
    seesaws: [
      { id: "l3_ss1", pivotX: 3100, pivotY: 910, halfLength: 165, maxAngleDeg: 14, initialTiltRight: true }
    ],
    buttons: [
      { id: "l3_btn", centerX: 2040, centerY: 795, radius: 48, targetId: "l3_gate", wirePoints: [[2040, 795], [2040, 680], [2158, 680], [2158, 745]] }
    ],
    gates: [
      { id: "l3_gate", x: 2140, baseY: 920, width: 36, height: 165 }
    ],
    stations: [
      { id: "l3_oven", x: 620, topY: 685, floorY: 880, type: "OVEN" },
      { id: "l3_press", x: 1850, topY: 630, floorY: 920, type: "FROSTING_PRESS", frostingColor: "CHOCOLATE" },
      { id: "l3_carousel", x: 2720, topY: 590, floorY: 880, type: "TOPPING_CAROUSEL", toppingType: "STAR_CANDY" }
    ],
    elevators: [],
    springPlungers: [],
    ferrisWheels: [],
    vacuumPipes: [
      { id: "l3_p_12", points: [[1015, 775], [1155, 795], [1210, 860], [1330, 865]], isCandyCane: true, exitVx: 165, exitVy: -80, duration: 1.05 },
      { id: "l3_p_23", points: [[2230, 870], [2390, 850], [2420, 790], [2555, 800]], isCandyCane: true, exitVx: 165, exitVy: -80, duration: 1.05 },
      { id: "l3_p_shop", points: [[3470, 890], [3525, 650], [3435, 380], [3435, 110]], isCandyCane: true, isShopDelivery: true, duration: 1.25 }
    ],
    stars: [
      { id: "l3_s1", x: 490, y: 760 },
      { id: "l3_s2", x: 1600, y: 665 },
      { id: "l3_s3", x: 3100, y: 805 }
    ]
  },

  // LEVEL 4: Space Chocolate Factory
  {
    index: 4,
    title: "Space Cocoa",
    theme: "SPACE",
    badgeColor: "#7A63FF",
    backdrop: "bg_space_chocolate.jpg",
    bgm: "bgm_space.mp3",
    gravityScale: 0.72,
    spawnX: 125,
    spawnY: 820,
    entryChuteX: 125,
    entryChuteTopY: 530,
    minSafeY: 1350,
    platforms: [
      { id: "l4_p1", x: 35, y: 940, width: 360 },
      { id: "l4_p2", x: 495, y: 800, width: 575 },
      { id: "l4_p3", x: 1260, y: 920, width: 200 },
      { id: "l4_p4", x: 1710, y: 920, width: 570 },
      { id: "l4_p5", x: 2485, y: 960, width: 515 },
      { id: "l4_p6", x: 3190, y: 740, width: 390 }
    ],
    springPlungers: [
      { id: "l4_sp1", x: 235, y: 912, width: 112, launchVx: 265, launchVy: -540 }
    ],
    conveyors: [
      { id: "l4_c1", x: 1455, y: 920, width: 260, height: 38, speed: 205, startsRight: true }
    ],
    elevators: [
      { id: "l4_el1", x: 3000, width: 190, bottomY: 960, topY: 740, thickness: 32, startAtTop: false }
    ],
    stations: [
      { id: "l4_oven", x: 760, topY: 605, floorY: 800, type: "OVEN" },
      { id: "l4_press", x: 1920, topY: 630, floorY: 920, type: "FROSTING_PRESS", frostingColor: "STAR_GLAZE" },
      { id: "l4_carousel", x: 2765, topY: 670, floorY: 960, type: "TOPPING_CAROUSEL", toppingType: "WHIPPED_CREAM" }
    ],
    trampolines: [
      { id: "l4_tr1", x: 2095, y: 894, width: 120, launchVx: 175, launchVy: -350 }
    ],
    buttons: [],
    gates: [],
    seesaws: [],
    ferrisWheels: [],
    cranes: [],
    vacuumPipes: [
      { id: "l4_p_12", points: [[1015, 750], [1155, 710], [1205, 840], [1330, 845]], isBubbleTube: true, exitVx: 165, exitVy: -70, duration: 1.05 },
      { id: "l4_p_23", points: [[2225, 810], [2385, 780], [2435, 880], [2560, 885]], isBubbleTube: true, exitVx: 165, exitVy: -70, duration: 1.05 },
      { id: "l4_p_shop", points: [[3470, 690], [3525, 520], [3435, 310], [3435, 110]], isBubbleTube: true, isShopDelivery: true, duration: 1.25 }
    ],
    stars: [
      { id: "l4_s1", x: 420, y: 620 },
      { id: "l4_s2", x: 1585, y: 815 },
      { id: "l4_s3", x: 3095, y: 665 }
    ]
  },

  // LEVEL 5: Grand Royal Purple Bakery
  {
    index: 5,
    title: "Royal Bakery",
    theme: "ROYAL",
    badgeColor: "#7C43BD",
    backdrop: "bg_bakery_plum.jpg",
    bgm: "bgm_royal.mp3",
    gravityScale: 1.0,
    spawnX: 115,
    spawnY: 820,
    entryChuteX: 115,
    entryChuteTopY: 530,
    minSafeY: 1350,
    platforms: [
      { id: "l5_p1", x: 35, y: 940, width: 145 },
      { id: "l5_p2", x: 425, y: 940, width: 300 },
      { id: "l5_p3", x: 860, y: 670, width: 210 },
      { id: "l5_p4", x: 1260, y: 920, width: 320 },
      { id: "l5_p5", x: 1740, y: 920, width: 540 },
      { id: "l5_p6", x: 2485, y: 940, width: 540 },
      { id: "l5_p7", x: 3220, y: 840, width: 360 }
    ],
    conveyors: [
      { id: "l5_c1", x: 175, y: 940, width: 255, height: 38, speed: 200, startsRight: true }
    ],
    ferrisWheels: [
      { id: "l5_fw1", centerX: 760, centerY: 810, radius: 135, angularSpeed: 0.80 }
    ],
    cranes: [
      { id: "l5_cr1", railMinX: 1525, railMaxX: 1865, railY: 500, cableLength: 160, speed: 138, grabRadius: 96 }
    ],
    trampolines: [
      { id: "l5_tr1", x: 1440, y: 894, width: 120, launchVx: 175, launchVy: -685 },
      { id: "l5_safe", x: 1585, y: 965, width: 145, launchVx: 140, launchVy: -715, isMarshmallowCushion: true }
    ],
    springPlungers: [
      { id: "l5_sp1", x: 2905, y: 912, width: 112, launchVx: 290, launchVy: -580 }
    ],
    stations: [
      { id: "l5_oven", x: 545, topY: 745, floorY: 940, type: "OVEN" },
      { id: "l5_press", x: 1355, topY: 630, floorY: 920, type: "FROSTING_PRESS", frostingColor: "LAVENDER" },
      { id: "l5_car1", x: 1985, topY: 630, floorY: 920, type: "TOPPING_CAROUSEL", toppingType: "PURPLE_SPRINKLES" },
      { id: "l5_car2", x: 2710, topY: 650, floorY: 940, type: "TOPPING_CAROUSEL", toppingType: "STAR_CANDY" }
    ],
    buttons: [],
    gates: [],
    elevators: [],
    seesaws: [],
    vacuumPipes: [
      { id: "l5_p_12", points: [[1015, 620], [1155, 635], [1205, 835], [1330, 845]], exitVx: 165, exitVy: -80, duration: 1.05 },
      { id: "l5_p_23", points: [[2225, 870], [2385, 870], [2420, 860], [2555, 865]], exitVx: 165, exitVy: -80, duration: 1.05 },
      {
        id: "l5_p_shop",
        points: [[3475, 790], [3540, 660], [3310, 590], [3290, 445], [3520, 385], [3435, 220], [3435, 105]],
        isShopDelivery: true,
        isBubbleTube: true,
        duration: 1.65
      }
    ],
    stars: [
      { id: "l5_s1", x: 760, y: 635 },
      { id: "l5_s2", x: 1650, y: 665 },
      { id: "l5_s3", x: 3100, y: 685 }
    ]
  }
];
