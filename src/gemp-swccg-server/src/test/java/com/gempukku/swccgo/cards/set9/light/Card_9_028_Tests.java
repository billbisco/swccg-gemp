package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nien", "9_28");
                    put("xwing", "1_145");
                    put("calrissian", "9_13");
                    put("lando", "5_6");
                    put("luke", "1_19");
                    put("endor", "8_68");
                }},
                new HashMap<>() {{
                    put("deathstar", "9_142");
                    put("shaft", "9_144");
                    put("vader", "1_168");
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
    public void NienNunbStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("nien").getBlueprint();

        assertEquals("Nien Nunb", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SULLUSTAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.NIEN_NUNB);
        }});
    }

    @Test
    public void NienNunbAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var nien = scn.GetLSCard("nien");
        var xwing = scn.GetLSCard("xwing");
        var endor = scn.GetLSCard("endor");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLocation(endor, xwing);
        scn.BoardAsPilot(xwing, nien);
        assertEquals(xwing.getBlueprint().getPower() + 2, scn.GetPower(xwing), scn.epsilon);
    }

    /** He pilots at the Coolant Shaft and peeks at the top card of the Reserve Deck. */
    private PhysicalCardImpl PeekAtTopCard(VirtualTableScenario scn) {
        var nien = scn.GetLSCard("nien");
        var xwing = scn.GetLSCard("xwing");
        var endor = scn.GetLSCard("endor");
        var deathstar = scn.GetDSCard("deathstar");
        var shaft = scn.GetDSCard("shaft");
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(shaft);
        scn.MoveCardsToLocation(shaft, xwing);
        scn.BoardAsPilot(xwing, nien);
        scn.SkipToLSTurn(Phase.CONTROL);
        var top = scn.GetTopOfLSReserveDeck();
        scn.LSUseCardAction(nien);
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        return top;
    }

    @Test
    public void NienNunbMayPlaceTopCardOfReserveDeckOnUsedPileOncePerTurnAtMobileSector() {
        var scn = GetScenario();
        var nien = scn.GetLSCard("nien");

        scn.StartGame();
        var top = PeekAtTopCard(scn);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertSame(top, scn.GetTopOfLSUsedPile());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(nien));
    }

    @Test
    public void NienNunbMayLeaveTopCardOnReserveDeck() {
        var scn = GetScenario();

        scn.StartGame();
        var top = PeekAtTopCard(scn);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertSame(top, scn.GetTopOfLSReserveDeck());
    }

    @Test
    public void NienNunbMayNotPeekAwayFromMobileSector() {
        var scn = GetScenario();
        var nien = scn.GetLSCard("nien");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, nien);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(nien));
    }

    @Test
    public void NienNunbAddsOneBattleDestinyWithGeneralCalrissian() {
        var scn = GetScenario();
        var nien = scn.GetLSCard("nien");
        var calrissian = scn.GetLSCard("calrissian");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, nien, luke, calrissian, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        assertEquals(1 + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void NienNunbDoesNotAddBattleDestinyWithAnotherLando() {
        var scn = GetScenario();
        var nien = scn.GetLSCard("nien");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, nien, luke, lando, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }
}
