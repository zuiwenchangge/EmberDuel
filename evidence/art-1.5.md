# 1.5 角色动作与声音

两张动作图集通过内置 image_gen 生成，分别参照项目里的 fighters.png 与 foes.png。沿用原立绘待机，新图只在蓄力、攻击与受击阶段出现。各个动作的取图范围在 Art.java，动画与镜头在 Arena.java。火焰、雾、飞鸟与灰烬由 Stage.java 绘制。所有音效、战斗配乐由 Sound.java 在本地合成。

## src/art/stances.png

Paint the next frames of my custom indie fantasy game using these two character designs. A production-ready TRANSPARENT sprite sheet, landscape 3:2 exactly 1536x1024. SIX separate full-body figures in an invisible strict grid of 3 columns by 2 rows. One figure centered per square cell. Keep all poses, all clothes and all weapons completely within each cell with clear transparent padding on all four sides, no overlap. No effects, no shadows, no ground, no dividing lines or words. Reproduce the same proportions, bright colors, gritty inked graphic novel gouache brushwork, thick clean black outlines and same costume details. Dramatic silhouettes to animate attacks. 
TOP ROW: ONLY the small scarlet pointed hood adventurer with a pitch black face and two glowing white eyes, ragged red cloak, teal tunic, silver gauntlets and boots, silver straight sword. All three facing RIGHT. TOP LEFT wind-up, knees deeply bent, sword raised overhead pointing back to the left about to strike. TOP CENTER attack impact, long low forward lunge to the RIGHT, arm fully extended to right, sword thrust horizontally far right, cape flies out behind left. TOP RIGHT hurt pose still facing right but recoiling backward to left, torso leaning back, sword dropping low to right. 
BOTTOM ROW: ONLY the identical rusty armored skeleton knight with gold plume, glowing orange eye and chipped butcher cleaver, all three facing LEFT. BOTTOM LEFT wind-up, cleaver raised high above his head. BOTTOM CENTER fierce low attack lunge to LEFT, cleaver slashing straight out to left, plume streaming to right. BOTTOM RIGHT struck by an opponent from the left, recoiling, head knocked back and torso arched backward toward right, his cleaver hanging down. 
Each character fully visible, no other objects. Transparent background.

## src/art/reactions.png

Create a companion set of combat animation sprites to my reference for my indie game. Transparent background. 1536 x 1024 landscape, 3 columns 2 rows, invisible grid with a generous transparent gutter between all cells. Exactly SIX isolated full body poses total. Full body uncropped with the boots, robes and all equipment within each cell. Redraw only these same three designs, exact matching costume, colors, materials and proportions. Each column has the same character twice in different animation frames. ALL SIX FACING LEFT, each single independent figure with no opponent. Epic dynamic inked motion, hand-drawn textured gouache, high contrast painterly fantasy, strong black contour lines.
TOP LEFT: purple plague doctor assassin from reference in full attack lunging to LEFT, one dagger arm thrust out left, one arm back, flying cloak streaming back.
TOP CENTER: the huge bulky spiked armored tank knight with gold crown from reference in action, leaning and bracing behind his massive red eye shield, shoving shield towards LEFT, his head visible. 
TOP RIGHT: the antlered hooded blue mage floating, bent over lunging to the LEFT, casting hand outstretched to the LEFT, orange fiery palm facing left, staff behind him, robes streaming to right.
BOTTOM LEFT: same purple beaked assassin staggered backward, arms flung apart after getting struck from the left, recoiling.
BOTTOM CENTER: same crowned heavy knight knocked off balance, leans back reeling from impact from the LEFT, shield tossed to his back.
BOTTOM RIGHT: same antlered mage and staff snap back, reeling dramatically from a blow from left, his robes swirling. 
No gore, no words, no shadows or ground, no borders, no FX or movement lines. Ensure every figure completely isolated from every other figure, centered in its own square cell with clear space between, no overlaps.
