package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_7_116_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("coruscant", "7_116");
                    put("xwing", "1_146");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("victory", "2_155");
                    put("bossk", "4_92");
                    put("slave", "5_177");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CoruscantStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("coruscant").getBlueprint();

        assertEquals("Coruscant", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals("Force drain +1 here. If Rebels control this system, Imperials and Imperial starships are deploy +2.", card.getLocationLightSideGameText());
        assertEquals("Your starships and pilots deploy -2 here.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CoruscantAddsOneToLightSideForceDrainHere() {
        var scn = GetScenario();
        var coruscant = scn.GetLSCard("coruscant");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLocation(coruscant, falcon);
        scn.BoardAsPilot(falcon, han);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(coruscant);
        scn.PassAllResponses();
        assertEquals(2 + 1, scn.GetForceDrainRemaining());
    }

    @Test
    public void CoruscantMakesDarkSideStarshipsDeployTwoLessHere() {
        var scn = GetScenario();
        var coruscant = scn.GetLSCard("coruscant");
        var victory = scn.GetDSCard("victory");

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToDSHand(victory);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(victory);
        scn.DSChooseCard(coruscant);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    private int forceUsedToDeployStormtrooper(VirtualTableScenario scn, boolean rebelControls) {
        var coruscant = scn.GetLSCard("coruscant");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var xwing = scn.GetLSCard("xwing");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLocation(coruscant, rebelControls ? falcon : xwing);
        if (rebelControls) {
            scn.BoardAsPilot(falcon, han);
        }
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CoruscantMakesImperialsDeployTwoMoreAnywhereOnlyWhileRebelsControlIt() {
        var scn = GetScenario();
        assertEquals(1 + 2, forceUsedToDeployStormtrooper(scn, true));
        //an X-wing alone has no Rebel aboard
        assertEquals(1, forceUsedToDeployStormtrooper(GetScenario(), false));
    }
}
