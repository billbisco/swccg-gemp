package com.gempukku.swccgo.cards.set4.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_176_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("carbine", "4_176");
                    put("dengar", "4_100");
                    put("vader", "1_168");
                    put("wuher", "1_198");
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
    public void DengarsBlasterCarbineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("carbine").getBlueprint();

        assertEquals("Dengar's Blaster Carbine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    private int forceUsedToDeployOn(VirtualTableScenario scn, PhysicalCardImpl warrior) {
        var carbine = scn.GetDSCard("carbine");
        var wuher = scn.GetDSCard("wuher");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior, wuher);
        scn.MoveCardsToDSHand(carbine);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(carbine);
        assertTrue(scn.DSHasCardChoiceNotAvailable(wuher));
        scn.DSChooseCard(warrior);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(warrior, carbine));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void DengarsBlasterCarbineDeploysOnDengarForOneOrOtherWarriorForThree() {
        var scn = GetScenario();
        assertEquals(1, forceUsedToDeployOn(scn, scn.GetDSCard("dengar")));
        var scn2 = GetScenario();
        assertEquals(3, forceUsedToDeployOn(scn2, scn2.GetDSCard("vader")));
    }

    private PhysicalCardImpl fireAtChewie(VirtualTableScenario scn, PhysicalCardImpl shooter, int destiny) {
        var carbine = scn.GetDSCard("carbine");
        var chewie = scn.GetLSCard("chewie");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, shooter, chewie);
        scn.AttachCardsTo(shooter, carbine);
        scn.DSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(carbine, "Fire");
        scn.DSChooseCard(chewie);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return chewie;
    }

    @Test
    public void DengarsBlasterCarbineHitsWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        //Chewbacca's ability is 2
        assertFalse(fireAtChewie(scn, scn.GetDSCard("dengar"), 1).isHit());
        var scn2 = GetScenario();
        assertTrue(fireAtChewie(scn2, scn2.GetDSCard("dengar"), 2).isHit());
    }

    @Test
    public void DengarsBlasterCarbineMakesTargetForfeitZeroOnlyIfHitByDengar() {
        var scn = GetScenario();
        assertEquals(0, Forfeit(scn, fireAtChewie(scn, scn.GetDSCard("dengar"), 5)), scn.epsilon);
        var scn2 = GetScenario();
        assertEquals(6, Forfeit(scn2, fireAtChewie(scn2, scn2.GetDSCard("vader"), 5)), scn2.epsilon);
    }
}
