package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_148_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("gall", "9_148");
                    put("tie", "1_304");
                    put("vader", "1_168");
                    put("rifle", "1_312");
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
    public void GallStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gall").getBlueprint();

        assertEquals("Gall", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals("Immune to Revolution.", card.getLocationLightSideGameText());
        assertEquals("While you occupy, once per battle you may choose a target just 'hit' by a blaster or rifle (except Permanent weapons) to be lost.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card);
    }

    @Test
    public void GallIsImmuneToRevolution() {
        var scn = GetScenario();
        var gall = scn.GetDSCard("gall");
        var revolution = scn.GetLSCard("revolution");

        scn.StartGame();
        scn.MoveLocationToTable(gall);
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(revolution);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(gall));
    }

    private void hitChewie(VirtualTableScenario scn, boolean occupy) {
        var gall = scn.GetDSCard("gall");
        var tie = scn.GetDSCard("tie");
        var vader = scn.GetDSCard("vader");
        var rifle = scn.GetDSCard("rifle");
        var chewie = scn.GetLSCard("chewie");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(gall);
        if (occupy) {
            scn.MoveCardsToLocation(gall, tie);
        }
        scn.MoveCardsToLocation(site, vader, chewie);
        scn.AttachCardsTo(vader, rifle);
        scn.DSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(chewie);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        scn.LSPass();
    }

    @Test
    public void GallLetsYouMakeTargetHitByRifleLostWhileYouOccupyIt() {
        var scn = GetScenario();
        var gall = scn.GetDSCard("gall");
        var chewie = scn.GetLSCard("chewie");

        hitChewie(scn, true);
        scn.DSUseCardAction(gall);
        scn.DSChooseCard(chewie);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, chewie);

        var scn2 = GetScenario();
        hitChewie(scn2, false);
        assertFalse(DSOffered(scn2, scn2.GetDSCard("gall")));
    }
}
