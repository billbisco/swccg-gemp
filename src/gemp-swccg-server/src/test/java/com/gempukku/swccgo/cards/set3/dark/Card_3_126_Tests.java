package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** He Hasn't Come Back Yet */
public class Card_3_126_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "3_126"); // He Hasn't Come Back Yet
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.LSStartingLocation("8_72"), StartingSetup.DSStartingLocation("1_295"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HeHasntComeBackYetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("He Hasn't Come Back Yet", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light's Lars' Moisture Farm (exterior), and your Mos Eisley (exterior), Docking Bay 94 and Cantina (interior) are on table. */
    private VirtualTableScenario GetScenarioWithHanAt(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site.equals("eisley") ? scn.GetDSStartingLocation() : site.equals("farm") ? scn.GetLSStartingLocation() : scn.GetDSCard(site), scn.GetLSCard("han"));
        return scn;
    }

    private void Target(VirtualTableScenario scn, PhysicalCardImpl character) {
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(character);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void HeHasntComeBackYetTargetIsMissingWhenDestinyPlusThreeExceedsAbility() {
        var scn = GetScenarioWithHanAt("eisley");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(1); // 1 + 3 > 3
        Target(scn, scn.GetLSCard("han"));
        assertTrue(scn.GetLSCard("han").isMissing());
    }

    @Test
    public void HeHasntComeBackYetTargetIsNotMissingWhenDestinyPlusThreeEqualsAbility() {
        var scn = GetScenarioWithHanAt("eisley");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(0); // 0 + 3 = 3
        Target(scn, scn.GetLSCard("han"));
        assertFalse(scn.GetLSCard("han").isMissing());
    }

    @Test
    public void HeHasntComeBackYetTargetIsNotMissingWhenTheDestinyDrawFails() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1)); // ability 1
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        Target(scn, scn.GetLSFiller(1));
        assertFalse(scn.GetLSFiller(1).isMissing());
    }

    private boolean MayTargetHanAt(String site) {
        var scn = GetScenarioWithHanAt(site);
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void HeHasntComeBackYetTargetsOnlyAtYourExteriorPlanetSitesExceptDockingBays() {
        assertTrue(MayTargetHanAt("eisley"));
        assertFalse(MayTargetHanAt("farm"));
        assertFalse(MayTargetHanAt("bay"));
        assertFalse(MayTargetHanAt("cantina"));
    }

    @Test
    public void HeHasntComeBackYetMayTargetYourOwnCharacterAlone() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        Target(scn, scn.GetDSCard("tarkin"));
        assertTrue(scn.GetDSCard("tarkin").isMissing());
    }

    @Test
    public void HeHasntComeBackYetTargetMustBeAlone() {
        var scn = GetScenarioWithHanAt("eisley");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void HeHasntComeBackYetPlaysOnlyDuringYourControlPhase() {
        var scn = GetScenarioWithHanAt("eisley");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
