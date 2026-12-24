package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tamtel", "1230_80");
                    put("bothan", "7_5");
                    put("ax", "6_90");
                    put("dune", "1_130");
                    put("luke", "1_19");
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
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TamtelSkreejStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tamtel").getBlueprint();
        assertEquals("Tamtel Skreej", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LANDO);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void TamtelSkreejDeploysOnlyToATatooineSiteAsAnUndercoverSpy() {
        var scn = GetScenario();
        var tamtel = scn.GetLSCard("tamtel");
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(tamtel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(tamtel);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, tamtel);
        assertTrue(tamtel.isUndercover());
    }

    private void tamtelAtMarketplace(VirtualTableScenario scn, boolean undercover) {
        var tamtel = scn.GetLSCard("tamtel");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tamtel);
        if (undercover) {
            scn.MakeCardGoUndercover(tamtel);
        }
        scn.MoveCardsToLocation(scn.GetLSCard("dune"), scn.GetLSCard("bothan"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void TamtelSkreejRelocatesYourCharacterAtARelatedSiteToHisSiteForFreeOnceDuringEachControlPhase() {
        var scn = GetScenario();
        var tamtel = scn.GetLSCard("tamtel");
        var bothan = scn.GetLSCard("bothan");
        tamtelAtMarketplace(scn, true);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(tamtel, "Relocate");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCard(bothan);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), bothan);
        assertEquals(force, scn.GetLSForcePileCount());
        scn.MoveCardsToLocation(scn.GetLSCard("dune"), bothan);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(tamtel, "Relocate"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(tamtel, "Relocate"));
    }

    @Test
    public void TamtelSkreejDeploysAVibroAxOnHimselfForFreeOncePerGame() {
        var scn = GetScenario();
        var tamtel = scn.GetLSCard("tamtel");
        var ax = scn.GetLSCard("ax");
        tamtelAtMarketplace(scn, true);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(ax);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(tamtel, "Vibro-Ax");
        scn.PassAllResponses();
        scn.LSChooseCard(ax);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tamtel, ax));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(tamtel, "Vibro-Ax"));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tamtel", "1230_80");
                    put("cantina", "1_128");
                    put("jawacamp", "1_131");
                    put("luke", "1_19");
                    put("ax", "6_90");
                    put("yavinbay", "1_136");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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

    private void LandoAtCantina(VirtualTableScenario scn, boolean undercover) {
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("jawacamp"));
        scn.MoveLocationToTable(scn.GetLSCard("yavinbay"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("tamtel"));
        if (undercover)
            scn.MakeCardGoUndercover(scn.GetLSCard("tamtel"));
    }

    @Test
    public void TamtelSkreejRelocatesDuringOpponentsControlPhaseToo() {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        LandoAtCantina(scn, true);
        scn.MoveCardsToLocation(scn.GetLSCard("jawacamp"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("tamtel"), "Relocate character"));
    }

    @Test
    public void TamtelSkreejCannotRelocateFromUnrelatedSiteOrWhenNotUndercover() {
        for (boolean undercover : new boolean[]{true, false}) {
            var scn = GetScenarioWithOtherCards();
            scn.StartGame();
            LandoAtCantina(scn, undercover);
            scn.MoveCardsToLocation(scn.GetLSCard(undercover ? "yavinbay" : "jawacamp"), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("tamtel"), "Relocate character"));
        }
    }
}
