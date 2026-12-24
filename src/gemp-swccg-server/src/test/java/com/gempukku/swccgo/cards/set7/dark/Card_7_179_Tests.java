package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Greeata */
public class Card_7_179_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("figrin", "1_9"); // Figrin D'an
                }},
                new HashMap<>() {{
                    put("card", "7_179"); // Greeata
                    put("rodian", "2_104"); // Rodian
                    put("lirin", "2_94"); // Lirin Car'n
                    put("market", "12_176"); // Tatooine: Marketplace
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("6_162"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GreeataStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Greeata", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.MUSICIAN);
        }});
        assertEquals(Species.RODIAN, card.getSpecies());
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** Greeata is at the Audience Chamber or at Marketplace; the Force used to deploy this character to this site. */
    private int GetForceUsed(String character, boolean greeataAtChamber, boolean toChamber) {
        var scn = GetScenario();
        var chamber = scn.GetDSStartingLocation();
        var market = scn.GetDSCard("market");
        scn.StartGame();
        scn.MoveLocationToTable(market);
        scn.MoveCardsToLocation(greeataAtChamber ? chamber : market, scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(toChamber ? chamber : market);
        scn.PassAllResponses();
        assertAtLocation(toChamber ? chamber : market, scn.GetDSCard(character));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void GreeataOtherRodiansDeployMinusOneToSameSite() {
        assertEquals(2 - 1, GetForceUsed("rodian", false, false));
        assertEquals(2, GetForceUsed("rodian", false, true));
    }

    @Test
    public void GreeataYourOtherMusiciansDeployMinusOneAnywhereWhileSheIsAtAudienceChamber() {
        assertEquals(2 - 1, GetForceUsed("lirin", true, true));
        assertEquals(2 - 1, GetForceUsed("lirin", true, false));
        assertEquals(2, GetForceUsed("lirin", false, true));
        assertEquals(2, GetForceUsed("rodian", true, false)); // not a musician
    }

    @Test
    public void GreeataYourOtherMusiciansAreForfeitPlusThreeWhileSheIsAtAudienceChamber() {
        var scn = GetScenario();
        var greeata = scn.GetDSCard("card");
        var lirin = scn.GetDSCard("lirin");
        var figrin = scn.GetLSCard("figrin"); // opponent's musician
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("market"));
        scn.MoveCardsToLocation(scn.GetDSCard("market"), greeata, lirin, figrin, scn.GetDSCard("rodian"));
        int opponents = scn.GetForfeit(figrin);
        int rodian = scn.GetForfeit(scn.GetDSCard("rodian"));
        assertEquals(3, scn.GetForfeit(lirin));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), greeata);
        assertEquals(3 + 3, scn.GetForfeit(lirin));
        assertEquals(2, scn.GetForfeit(greeata));
        assertEquals(opponents, scn.GetForfeit(figrin));
        assertEquals(rodian, scn.GetForfeit(scn.GetDSCard("rodian")));
    }

    @Test
    public void GreeataUsesOneForceToTakeARodianIntoHandOnceDuringEachOfYourControlPhases() {
        var scn = GetScenario();
        var greeata = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), greeata);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(greeata));
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("rodian"), scn.GetDSCard("lirin"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(greeata);
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, scn.GetDSCard("rodian")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("lirin")));
        scn.DSChooseCard(scn.GetDSCard("rodian"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("rodian"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(greeata));
    }

    @Test
    public void GreeataNeedsOneForceToTakeARodianIntoHand() {
        for (int force : new int[]{0, 1}) {
            var scn = GetScenario();
            var greeata = scn.GetDSCard("card");
            scn.StartGame();
            var other = scn.GetDSFiller(1);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), greeata, other);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DrainDSForcePileTo(force);
            // any other action first, so that the choices are worked out with this Force Pile
            scn.DSExecuteAdHocEffect(greeata, new LoseCardFromTableEffect(new TopLevelGameTextAction(greeata, greeata.getCardId()), other));
            scn.PassAllResponses();
            scn.LSPass();
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertEquals(force, scn.GetDSForcePileCount());
            assertEquals(force == 1, scn.DSCardActionAvailable(greeata));
        }
    }
}
