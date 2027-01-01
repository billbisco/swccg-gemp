package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Giran */
public class Card_6_106_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "6_106"); // Giran
                    put("chamber", "6_162"); // Audience Chamber
                    put("bib", "6_98"); // Bib
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GiranStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Giran", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.NIKTO, card.getSpecies());
    }

    @Test
    public void GiranDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    private int GetPowerInBattle(String player, boolean palace) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        var site = palace ? scn.GetDSCard("chamber") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.StartBattleAndSkipToWeaponsSegment(player, site);
        return scn.GetPower(scn.GetDSCard("card"));
    }

    @Test
    public void GiranPowerPlusThreeOnlyWhenDefendingBattleAtJabbasPalaceSite() {
        assertEquals(2 + 3, GetPowerInBattle(VirtualTableScenario.LS, true));
        assertEquals(2, GetPowerInBattle(VirtualTableScenario.DS, true));
        assertEquals(2, GetPowerInBattle(VirtualTableScenario.LS, false));
    }

    @Test
    public void GiranMayForfeitInPlaceOfHitAlienLeaderPresentWhichIsRestoredToNormal() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("bib"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("bib"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("bib").isHit());
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromReserveDeck();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("bib"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("bib").isHit());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bib"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }
}
