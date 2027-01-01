package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

public class Card_601_169_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("back", "601_169");
                    put("ric", "12_24");
                    put("panaka", "12_2");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void IveDecidedToGoBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("back").getBlueprint();

        assertEquals("I've Decided To Go Back", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void IveDecidedToGoBackDeploysRicOrPanakaFromReserveDeckForOneForce() {
        var scn = GetScenario();
        var back = scn.GetLSCard("back");
        var ric = scn.GetLSCard("ric");
        var panaka = scn.GetLSCard("panaka");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(back);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(ric, panaka, luke);
        scn.EnsureLSForcePile(9);
        scn.MoveCardsToTopOfLSReserveDeck(ric, panaka, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(back, "Deploy a card");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(ric);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, ric);
        assertEquals(force - 1 - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void IveDecidedToGoBackRetrievesRicForOneForce() {
        var scn = GetScenario();
        var back = scn.GetLSCard("back");
        var ric = scn.GetLSCard("ric");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSHand(back);
        scn.MoveCardsToTopOfLSLostPile(ric, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(back, "Retrieve a card");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(ric);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, ric);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario RicDefends(boolean alone) {
        var scn = GetScenario();
        var back = scn.GetLSCard("back");
        var ric = scn.GetLSCard("ric");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, ric, vader);
        if (!alone) scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLSHand(back);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        return scn;
    }

    @Test
    public void IveDecidedToGoBackHelpsAbilityThreeCharacterDefendingAlone() {
        var scn = RicDefends(true);
        var back = scn.GetLSCard("back");
        var ric = scn.GetLSCard("ric");
        assertEquals(0, scn.GetLSBattleDestinyCount());
        scn.LSPlayCard(back, "power +2");
        scn.PassAllResponses();
        assertEquals(5, scn.GetPower(ric));
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void IveDecidedToGoBackMayNotHelpCharacterWhoIsNotAlone() {
        var scn = RicDefends(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("back"), "power +2"));
    }
}
