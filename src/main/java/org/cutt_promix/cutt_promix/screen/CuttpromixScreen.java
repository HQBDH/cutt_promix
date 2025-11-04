package org.cutt_promix.cutt_promix.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.cutt_promix.cutt_promix.Cutt_promix;
import org.cutt_promix.cutt_promix.menu.CutTableMenu;

//这个是农夫乐事的配方爬取所要的
// 这是我们需要的砧板(Cutting Board)的类
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
// 这是我们需要的配方类型
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
// 这是配方类型的注册表
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.List;
import java.util.stream.Collectors;

// VVVV 修复：导入 'ArrayList' 和 'Minecraft' VVVV
import java.util.ArrayList;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.stream.Collectors;
//发送的网络数据报
import org.cutt_promix.cutt_promix.network.ModMessages;
import org.cutt_promix.cutt_promix.network.PacketSetForcedRecipe;
public class CuttpromixScreen extends AbstractContainerScreen<CutTableMenu> {

    // 1. 定义GUI纹理路径
    // 假设你的纹理在 resources/assets/cutt_promix/textures/gui/cut_table_gui.png
    private static final ResourceLocation GUI_TEXTURE = new ResourceLocation(Cutt_promix.MODID, "textures/gui/cut_table_gui.png");
    //配方列表贴图和变量
    //
    private static final ResourceLocation RECIPE_ROW_TEXTURE = new ResourceLocation(Cutt_promix.MODID, "textures/gui/cut_table_gui.png");
    // (您必须在语言文件中定义, 见第3步)
    private static final Component TAG_TOOLTIP = Component.translatable("gui.cutt_promix.tag_marker");
    private List<CuttingBoardRecipe> recipesToDisplay = new ArrayList<>();
    //不太存在
    // 状态追踪，用于检测变化
    private ItemStack lastHeldItem = ItemStack.EMPTY;
    private ItemStack lastBoardItem = ItemStack.EMPTY;

    // 滚动
    private int scrollOffset = 0;
    private int maxScroll = 0;
    // 列表区域定义 (GUI左侧的空白区域)这个是配方显示列表规划
    private int listAreaX = 5;
    private int listAreaY = 18;
    //
    private int listAreaWidth = 94; // 列表区域宽度
    private int listAreaHeight = 140; // 列表区域高度 (166 - 7*2)
    private int rowHeight = 27; // 每行的高度 (必须匹配 recipe_row.png)
    private int maxRowsVisible = 0;
    //新增：切换按钮的状态和位置
    private boolean isToggleActive = false;
    private final int toggleX = 171;
    private final int toggleY = 56;
    private final int toggleSize = 17;
    //您必须在您的 cut_table_gui.png 贴图上绘制这两个状态
    // (我假设“关闭”状态在 (279, 101)，“开启”状态在 (279, 118))
    private final int toggleU_Off = 345;  // 关闭状态 X
    private final int toggleV_Off = 143;  // 关闭状态 Y
    private final int toggleU_On = 327;   // 开启状态 X
    private final int toggleV_On = 143;   // 开启状态 Y

    //用于在浏览槽旁边显示Tag标记的状态
    private boolean displayInputTag = false;
    private boolean displayToolTag = false;
//滑块使用的贴图，
    private boolean isDraggingScrollbar = false;
    private final int scrollbarX = 94; // 列表区域X(5) + 宽度(94) + 间距(1) = 100
    private final int scrollbarY = 18;  // 同 listAreaY
    private final int scrollbarWidth = 6;
    private final int scrollbarHeight = 27; // 滑块手柄的高度
    private final int scrollbarTrackHeight = 113; // 可滑动区域 (140 - 27)
    private final int scrollbarTrackY = 18; // 同 listAreaY
    //点击的配方ID
    private ResourceLocation selectedRecipeId = null;//这里应该存储的是一个字段，因为ID是整合出来的
    public CuttpromixScreen(CutTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();

        // 2. 设置GUI的实际大小 (根据您的需求：276*166)
        this.imageWidth = 276;
        this.imageHeight = 166;

        // 3. 计算GUI左上角的屏幕坐标 (自动居中)
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;

        // 计算滚动 VVVV
        this.maxRowsVisible = this.listAreaHeight / this.rowHeight; // 152 / 27 = 5 行

        // 立即更新一次配方
        this.lastHeldItem = ItemStack.EMPTY; // 强制更新
        this.lastBoardItem = ItemStack.EMPTY; // 强制更新
        this.updateRecipesIfNeeded(); // 调用 // 调用 tick 来加载初始配方
    }
    //这里有无法重写的问题，其实是因为这是个自定义方法故不用加
  //  @Override
    public void updateRecipesIfNeeded() {
  //      super.tick();
        //不能在这里调用 super.tick()

        // 确保玩家和世界存在
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.level == null) {
            return;
        }

        Player player = this.minecraft.player;
        ItemStack heldItem = player.getMainHandItem(); // 1. 获取玩家手持物品
        ItemStack boardItem = ItemStack.EMPTY; // 默认砧板为空

        // 2. 获取砧板方块实体
        // 我们使用 menu.getBlockPos() 来获取我们方块的位置，然后 .above() 来获取其上方的方块
        // (这假设您的 CutTableBlockEntity 总是被 CuttingBoardBlockEntity 放在上面)这个是什么意思？
        BlockEntity be = this.minecraft.level.getBlockEntity(this.menu.getBlockPos().above());
        if (be instanceof CuttingBoardBlockEntity cbe) {
            // 如果它是一个砧板，获取它存储的物品
            boardItem = cbe.getStoredItem();
        }

        //检查手持物品或砧板物品是否已更改
        if (!ItemStack.isSameItem(heldItem, this.lastHeldItem) || !ItemStack.isSameItem(boardItem, this.lastBoardItem)) {
            // 状态已更改，更新配方列表
            this.lastHeldItem = heldItem.copy();
            this.lastBoardItem = boardItem.copy();
            this.updateFilteredRecipes(boardItem, heldItem);
        }
    }


    //新增：更新配方列表的逻辑
    /**
     * 根据砧板物品和手持物品过滤配方
     */
    private void updateFilteredRecipes(ItemStack boardItem, ItemStack heldItem) {
        // 清空旧列表
        this.recipesToDisplay.clear();

        // 如果砧板为空或手持为空，则没有配方，直接返回
        if (boardItem.isEmpty() || heldItem.isEmpty()) {
            this.scrollOffset = 0;
            this.maxScroll = 0;
//这个其实是情况浏览槽和tag描绘
            this.menu.getDisplayContainer().clearContent();
            this.displayInputTag = false;
            this.displayToolTag = false;
            //如果配方取消就清空
            clearForcedRecipe();
            return;
        }

        // 获取所有砧板配方
        List<CuttingBoardRecipe> allRecipes = Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CUTTING.get());
        // 根据您“输入是砧板物品，用具是手持物品”的规则进行过滤
        this.recipesToDisplay = allRecipes.stream()
                .filter(recipe ->
                        !recipe.getIngredients().isEmpty() && // 确保配方有输入
                                recipe.getIngredients().get(0).test(boardItem) && // 检查砧板物品是否匹配配方输入
                                recipe.getTool().test(heldItem) // 检查手持物品是否匹配配方工具
                )
                .collect(Collectors.toList());

        // 更新滚动条
        this.maxScroll = Math.max(0, this.recipesToDisplay.size() - this.maxRowsVisible);
        // 重置滚动条
        this.scrollOffset = 0;
        //过滤，进入GUI的时候也清空（复原）
        this.menu.getDisplayContainer().clearContent();
        this.displayInputTag = false;
        this.displayToolTag = false;
        clearForcedRecipe();
    }

    private void clearForcedRecipe() {
        if (this.isToggleActive) {
            // 如果切换按钮是“激活”状态，则将其重置并通知服务器
            this.isToggleActive = false;
            // new PacketSetForcedRecipe(null) 是正确的，因为构造函数接受 null
         //原   ModMessages.sendToServer(new PacketSetForcedRecipe(null));
            ModMessages.sendToServer(new PacketSetForcedRecipe((ResourceLocation) null));
        }
        this.selectedRecipeId = null; // 清除本地选择
    }
    /**
     * 绘制背景纹理
     */
    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, GUI_TEXTURE);

        int relX = this.leftPos;
        int relY = this.topPos;

        // 1. 绘制主GUI背景
        guiGraphics.blit(GUI_TEXTURE, relX, relY, 0, 0, this.imageWidth, this.imageHeight, 512, 256);
        // 2. 定义列表的绝对屏幕坐标绘制 *动态* 配方列
        int listX = relX + this.listAreaX;
        int listY = relY + this.listAreaY;

        // 3. 启用剪裁 (Scissor)，防止列表画出界限
        guiGraphics.enableScissor(listX, listY, listX + this.listAreaWidth, listY + this.listAreaHeight);

        // 4. 循环绘制可见的配方行
        for (int i = 0; i < this.maxRowsVisible; i++) {
            int recipeIndex = i + this.scrollOffset;
            if (recipeIndex >= recipesToDisplay.size()) {
                break; // 没有更多配方了
            }

            CuttingBoardRecipe recipe = recipesToDisplay.get(recipeIndex);//从 “待显示的配方列表” 中，获取当前要绘制的那一个配方对象。
            int rowY = listY + (i * this.rowHeight)+i;//计算当前这一行配方在屏幕上的垂直坐标（Y 轴位置），确保每行配方按顺序排列

            // 4.1. 绘制行背景
            RenderSystem.setShaderTexture(0, RECIPE_ROW_TEXTURE);
            guiGraphics.blit(RECIPE_ROW_TEXTURE, listX, rowY, 279, 73, 88, this.rowHeight, 512, 256);

            // 4.2. 获取要显示的物品 (处理Tag)
            long cycle = (this.minecraft.level.getGameTime() / 30L);

            Ingredient inputIngredient = recipe.getIngredients().get(0);
            Ingredient toolIngredient = recipe.getTool();
            // 注意: getResults() 返回 List<ChanceResult>，我们取第一个结果的 ItemStack
            ItemStack outputStack = recipe.getResults().get(0);

            ItemStack inputStack = getCyclingStack(inputIngredient, cycle);
            ItemStack toolStack = getCyclingStack(toolIngredient, cycle);

            boolean inputIsTag = inputIngredient.getItems().length > 1;
            boolean toolIsTag = toolIngredient.getItems().length > 1;

            // 4.3. 绘制物品 (x+4, x+31, x+58 是行内的偏移)
            guiGraphics.renderItem(inputStack, listX + 4, rowY + 6);
            guiGraphics.renderItem(toolStack, listX + 31, rowY + 6);
            guiGraphics.renderItem(outputStack, listX + 68, rowY +6);
//要注意和点击区域的统一
            // 绘制数量 (如果输出大于1)
            // (使用 renderItemDecorations 来正确绘制堆叠数量)
            if (outputStack.getCount() > 1) {
                guiGraphics.renderItemDecorations(this.font, outputStack, listX + 70, rowY + 7);
            }

            // 4.4. 绘制 Tag 标记 "*"
            int tagColor = 0xFFFFFF; // 白色
            if (inputIsTag) {
                // (x = 4 + 8 = 12, y = 1 + 10 = 11) -> (x = 4+6, y = 1+9)
                guiGraphics.drawString(this.font, "*", listX + 14, rowY + 17, tagColor);
            }
            if (toolIsTag) {
                // (x = 31 + 8 = 39, y = 11) -> (x = 31+6, y = 1+9)
                guiGraphics.drawString(this.font, "*", listX + 41, rowY + 17, tagColor);
            }

        }
        // 5. 关闭剪裁
        guiGraphics.disableScissor();
        // ^^^^ 修改结束 ^^^^
        //绘制按钮部分
        int u = this.isToggleActive ? this.toggleU_On : this.toggleU_Off;
        int v = this.isToggleActive ? this.toggleV_On : this.toggleV_Off;
        //327X轴，143Y轴
        guiGraphics.blit(GUI_TEXTURE, relX + this.toggleX, relY + this.toggleY, u, v, this.toggleSize, this.toggleSize, 512, 256);
        // 新增：绘制浏览槽的 Tag 标记
        // (坐标来自 CutTableMenu 中 Slot 9 和 10 的定义)
        int browseSlot1X = relX + 195; // (200 - 5)
        int browseSlot1Y = relY + 14;  // (5 + 9)
        int browseSlot2X = relX + 218; // (200 + 18)
        int browseSlot2Y = relY + 14;  // (5 + 9)
        int tagColor = 0xFFFFFF;

        if (this.displayInputTag) {
            // (195+12, 14+12) -> (x+12, y+12)
            guiGraphics.drawString(this.font, "*", browseSlot1X + 12, browseSlot1Y + 12, tagColor);
        }
        if (this.displayToolTag) {
            // (218+12, 14+12)
            guiGraphics.drawString(this.font, "*", browseSlot2X + 12, browseSlot2Y + 12, tagColor);
        }
// 绘制滑块 (Q3) VVVV
        // 计算滑块Y位置
        int scrollHandleYOffset = 0;
        if (this.maxScroll > 0) {
            scrollHandleYOffset = (int) (((float)this.scrollOffset / (float)this.maxScroll) * (float)this.scrollbarTrackHeight);
        }
        int scrollHandleY = this.topPos + this.scrollbarY + scrollHandleYOffset;

        // 选择贴图 (0, 199) 或 (6, 199)
        int u1 = this.isDraggingScrollbar ? 6 : 0;
        int v1 = 199;

        // 绘制滑块
        guiGraphics.blit(GUI_TEXTURE, this.leftPos + this.scrollbarX, scrollHandleY, u1, v1, this.scrollbarWidth, this.scrollbarHeight, 512, 256);
        // ^^^^ 新增结束 ^^^^
    }

    /**
     * 辅助方法：获取Ingredient中循环显示的物品
     */
    private ItemStack getCyclingStack(Ingredient ingredient, long cycle) {
        ItemStack[] items = ingredient.getItems();
        if (items.length == 0) {
            return ItemStack.EMPTY;
        }
        // 使用游戏时间来循环播放Tag中的物品
        return items[(int) (cycle % items.length)];
    }

    /**
     * 绘制前景（例如标题、Tooltips）
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        this.updateRecipesIfNeeded();
        // 1.20.1 中，先渲染背景
        this.renderBackground(guiGraphics);
        // 再调用父类渲染，它会调用 renderBg 和 renderLabels
        super.render(guiGraphics, mouseX, mouseY, delta);
        // 最后渲染工具提示 (Tooltips)
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        //新增：为配方列表渲染 Tooltips
        renderRecipeListTooltips(guiGraphics, mouseX, mouseY);
    }
    //点击事件的处理
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // 1. 检查是否点击了 "切换按钮"
        // 1. 检查是否点击了 "切换按钮"
        if (isHovering(this.leftPos + toggleX, this.topPos + toggleY, toggleSize, toggleSize, (int)mouseX, (int)mouseY)) {
            // 关键修改：激活按钮前，必须有选中的配方（避免发送null）
            if (!this.isToggleActive) {
                // 要激活时，判断是否有选中的配方
                if (this.selectedRecipeId == null) {
                    // 没有选中配方，不激活按钮，直接返回
                    return true;
                }
                // 有选中配方，允许激活
                this.isToggleActive = true;
            } else {
                // 取消激活时，正常执行
                this.isToggleActive = false;
            }
            ResourceLocation idToSend = this.isToggleActive ? this.selectedRecipeId : null;
            ModMessages.sendToServer(new PacketSetForcedRecipe(idToSend));
         //   System.out.println("切换按钮点击，isToggleActive: " + isToggleActive + "，发送配方 ID: " + idToSend);
            // ^^^^ 修改结束 ^^^^

            return true; // 消耗点击事件
        }
        //滑块的赋值
        int scrollHandleYOffset = 0;
        if (this.maxScroll > 0) {
            scrollHandleYOffset = (int) (((float)this.scrollOffset / (float)this.maxScroll) * (float)this.scrollbarTrackHeight);
        }
        int handleX = this.leftPos + this.scrollbarX;
        int handleY = this.topPos + this.scrollbarY + scrollHandleYOffset;

        if (isHovering(handleX, handleY, this.scrollbarWidth, this.scrollbarHeight, (int)mouseX, (int)mouseY)) {
            this.isDraggingScrollbar = true;
            return true; // 消耗点击
        }

        // 2. 检查是否点击了 "配方列表"
        int listX = this.leftPos + this.listAreaX;
        int listY = this.topPos + this.listAreaY;

        if (mouseY >= listY && mouseY < listY + this.listAreaHeight && mouseX >= listX && mouseX < listX + this.listAreaWidth) {

            int targetRowIndex = -1; // 用于存储匹配到的行索引（替代原来的 rowIndex）
            // 循环遍历每个可见行，计算该行渲染时的实际 Y 坐标（含 +i 偏移）
            for (int i = 0; i < this.maxRowsVisible; i++) {
                // 关键：同步渲染时的 "+i" 偏移逻辑，计算当前行实际渲染的 Y 坐标
                int renderedRowY = listY + (i * this.rowHeight) + i;
                // 判断鼠标 Y 坐标是否落在当前行的范围内（[renderedRowY, renderedRowY + rowHeight)）
                if (mouseY >= renderedRowY && mouseY < renderedRowY + this.rowHeight) {
                    targetRowIndex = i; // 匹配到当前行，记录索引
                    break;
                }
            }

            // 如果未匹配到任何行，直接返回（不消耗点击事件）
            if (targetRowIndex == -1) {
                return super.mouseClicked(mouseX, mouseY, button);
            }

            // 计算实际配方索引（替代原来的 recipeIndex）
            int recipeIndex = targetRowIndex + this.scrollOffset;

            if (recipeIndex < recipesToDisplay.size()) {
                // 选择新配方前重置旧的强制配方
                if (this.isToggleActive || this.selectedRecipeId != null) {
                    this.isToggleActive = false;
                    ModMessages.sendToServer(new PacketSetForcedRecipe((ResourceLocation) null));
                    System.out.println("选择新配方前重置旧强制配方");
                }

                CuttingBoardRecipe recipe = recipesToDisplay.get(recipeIndex);
                long cycle = (this.minecraft.level.getGameTime() / 30L);

                Ingredient inputIngredient = recipe.getIngredients().get(0);
                Ingredient toolIngredient = recipe.getTool();
                ItemStack outputStack = recipe.getResults().get(0);
                ItemStack inputStack = getCyclingStack(inputIngredient, cycle);
                ItemStack toolStack = getCyclingStack(toolIngredient, cycle);

                this.menu.getDisplayContainer().setItem(0, inputStack.copy());
                this.menu.getDisplayContainer().setItem(1, toolStack.copy());
                this.menu.getDisplayContainer().setItem(2, outputStack.copy());
                this.displayInputTag = inputIngredient.getItems().length > 1;
                this.displayToolTag = toolIngredient.getItems().length > 1;

                //新增：存储选中的配方 ID
                this.selectedRecipeId = recipe.getId();

                // 如果切换按钮已激活，立即发送更新服务器上的强制配方
                if (this.isToggleActive) {
                    ModMessages.sendToServer(new PacketSetForcedRecipe(this.selectedRecipeId));
                }
                //新增结束

                return true; // 消耗点击事件
            }
        }

        // 3. 如果都不是，则执行父类的默认点击 (例如点击插槽)
        return super.mouseClicked(mouseX, mouseY, button);
    }
    //处理滑块释放
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) { // 仅左键
            this.isDraggingScrollbar = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
    //新增结束

    //处理滑块拖动
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.isDraggingScrollbar) {
            // 计算新的 scrollOffset
            int trackTop = this.topPos + this.scrollbarTrackY;
            double relativeY = mouseY - trackTop;

            // 钳制
            relativeY = Math.max(0, relativeY);
            relativeY = Math.min(this.scrollbarTrackHeight, relativeY);

            if (this.maxScroll > 0) {
                this.scrollOffset = (int) Math.round((relativeY / (double)this.scrollbarTrackHeight) * this.maxScroll);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }
    //新增结束
    // 渲染配方列表的 Tooltips VVVV
    private void renderRecipeListTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int listX = this.leftPos + this.listAreaX;
        int listY = this.topPos + this.listAreaY;

        if (mouseY >= listY && mouseY < listY + this.listAreaHeight && mouseX >= listX && mouseX < listX + this.listAreaWidth) {
            int rowIndex = (mouseY - listY) / this.rowHeight;
            int recipeIndex = rowIndex + this.scrollOffset;

            if (recipeIndex < recipesToDisplay.size()) {
                CuttingBoardRecipe recipe = recipesToDisplay.get(recipeIndex);
                int rowY = listY + (rowIndex * this.rowHeight);
                long cycle = (this.minecraft.level.getGameTime() / 30L);

                Ingredient inputIngredient = recipe.getIngredients().get(0);
                Ingredient toolIngredient = recipe.getTool();
                ItemStack outputStack = recipe.getResults().get(0);

                // (使用您调整后的坐标)
                if (isHovering(listX + 4, rowY + 5, 16, 16, mouseX, mouseY)) {
                    renderTagTooltip(guiGraphics, mouseX, mouseY, inputIngredient, getCyclingStack(inputIngredient, cycle));
                }
                else if (isHovering(listX + 35, rowY + 5, 16, 16, mouseX, mouseY)) {
                    renderTagTooltip(guiGraphics, mouseX, mouseY, toolIngredient, getCyclingStack(toolIngredient, cycle));
                }
                else if (isHovering(listX + 66, rowY + 5, 16, 16, mouseX, mouseY)) {
                    guiGraphics.renderTooltip(this.font, outputStack, mouseX, mouseY);
                }
            }
        }
    }

    /**
     * 辅助方法：渲染带 Tag 标记的 Tooltip
     */
    private void renderTagTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY, Ingredient ingredient, ItemStack stack) {
        // 获取物品默认的 tooltip
        List<Component> tooltip = getTooltipFromItem(Minecraft.getInstance(), stack);

        // 如果是 Tag (Ingredient 包含多个物品)，添加额外说明
        if (ingredient.getItems().length > 1) {
            tooltip.add(Component.empty()); // 添加一个空行
            tooltip.add(TAG_TOOLTIP); // 添加 "* Any item from tag"
        }

        guiGraphics.renderTooltip(this.font, tooltip, stack.getTooltipImage(), mouseX, mouseY);
    }

    /**
     * 辅助方法：检查鼠标悬停
     */
    private boolean isHovering(int x, int y, int width, int height, int mouseX, int mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
    // ^^^^ 新增结束 ^^^^


    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // 绘制GUI标题
        guiGraphics.drawString(this.font, this.title, 150, 6, 4210752); // 4210752 是默认的文本颜色
    }

    // VVVV 新增：处理鼠标滚动 VVVV
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int listX = this.leftPos + this.listAreaX;
        int listY = this.topPos + this.listAreaY;

        // 确保鼠标在列表区域内才响应滚动
        if (mouseY >= listY && mouseY < listY + this.listAreaHeight && mouseX >= listX && mouseX < listX + this.listAreaWidth) {

            // delta > 0 是向上滚, < 0 是向下滚
            this.scrollOffset -= (int) delta;

            // 限制滚动范围
            if (this.scrollOffset < 0) {
                this.scrollOffset = 0;
            } else if (this.scrollOffset > this.maxScroll) {
                this.scrollOffset = this.maxScroll;
            }
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, delta);
    }

}