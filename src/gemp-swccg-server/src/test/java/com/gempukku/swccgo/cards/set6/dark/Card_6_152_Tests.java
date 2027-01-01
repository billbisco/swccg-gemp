package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_152_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gone", "5_34");
                    put("scoundrel", "5_53");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("fodder", "6_152");
                    put("bantha", "1_307");
                    put("tusken", "1_196");
                    put("taym", "6_124");
                    put("weequay", "6_132");
                    put("trooper", "1_194");
                    put("rifle", "1_317");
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
    public void BanthaFodderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fodder").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side takes the card into hand; only the four kinds of cards named may be chosen. */
    private void DSTakes(VirtualTableScenario scn, PhysicalCardImpl card) {
        var fodder = scn.GetDSCard("fodder");
        var bantha = scn.GetDSCard("bantha");
        var tusken = scn.GetDSCard("tusken");
        var taym = scn.GetDSCard("taym");
        var weequay = scn.GetDSCard("weequay");
        var rifle = scn.GetDSCard("rifle");
        scn.MoveCardsToDSHand(fodder);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(bantha, tusken, taym, weequay, rifle);
        scn.DSPlayCard(fodder);
        scn.PassAllResponses();
        assertEquals(4, scn.DSGetSelectableCount());
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertInHand(card);
        assertInZone(Zone.USED_PILE, fodder);
    }

    @Test
    public void BanthaFodderTakesBanthaIntoHand() {
        var scn = GetScenario();
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        DSTakes(scn, bantha);
    }

    @Test
    public void BanthaFodderTakesTuskenRaiderIntoHand() {
        var scn = GetScenario();
        var tusken = scn.GetDSCard("tusken");

        scn.StartGame();
        DSTakes(scn, tusken);
    }

    @Test
    public void BanthaFodderTakesTaymDrengarenIntoHand() {
        var scn = GetScenario();
        var taym = scn.GetDSCard("taym");

        scn.StartGame();
        DSTakes(scn, taym);
    }

    @Test
    public void BanthaFodderTakesWeequayIntoHand() {
        var scn = GetScenario();
        var weequay = scn.GetDSCard("weequay");

        scn.StartGame();
        DSTakes(scn, weequay);
    }

    @Test
    public void BanthaFodderCancelsAsGoodAsGone() {
        var scn = GetScenario();
        //test1: Han stays on table
        var gone = scn.GetLSCard("gone");
        var han = scn.GetLSCard("han");
        var fodder = scn.GetDSCard("fodder");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, han);
        scn.MoveCardsToDSHand(fodder);
        scn.MoveCardsToLSHand(gone);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSPlayCard(gone);
        scn.LSChooseCard(han);
        scn.PassForceUseResponses();
        scn.DSPlayCard(fodder, "Cancel");
        scn.PassAllResponses();
        assertAtLocation(site, han); //test1
        assertInZone(Zone.LOST_PILE, gone);
        assertInZone(Zone.USED_PILE, fodder);
    }

    @Test
    public void BanthaFodderCancelsInnocentScoundrel() {
        var scn = GetScenario();
        //test1: Dark Side has to choose nothing
        var scoundrel = scn.GetLSCard("scoundrel");
        var han = scn.GetLSCard("han");
        var fodder = scn.GetDSCard("fodder");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, han, trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.MoveCardsToDSHand(fodder);
        scn.MoveCardsToLSHand(scoundrel);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(han);
        scn.PassForceUseResponses();
        scn.LSPlayCard(scoundrel);
        scn.DSPlayCard(fodder, "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scoundrel);
        assertInZone(Zone.USED_PILE, fodder);
    }
}
