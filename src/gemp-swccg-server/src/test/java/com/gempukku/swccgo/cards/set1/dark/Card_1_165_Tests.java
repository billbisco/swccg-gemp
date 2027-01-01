package com.gempukku.swccgo.cards.set1.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_165_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("bast", "1_165");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("droid", "1_192");
                    put("ship", "1_302");
                    put("tatooine", "1_289");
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
    public void ChiefBastStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bast").getBlueprint();

        assertEquals("Chief Bast", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card);
    }

    @Test
    public void ChiefBastAddsTwoToPowerOfWhatHePilots() {
        var scn = GetScenario();
        var bast = scn.GetDSCard("bast");
        var ship = scn.GetDSCard("ship");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship);
        int power = scn.GetPower(ship);
        scn.BoardAsPilot(ship, bast);
        assertEquals(power + 2, scn.GetPower(ship));
    }

    @Test
    public void ChiefBastIsPowerPlusOneAtSameSiteAsTarkin() {
        var scn = GetScenario();
        var bast = scn.GetDSCard("bast");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bast);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tarkin);
        assertEquals(2, scn.GetPower(bast));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin);
        assertEquals(3, scn.GetPower(bast));
    }

    @Test
    public void ChiefBastEvacuatesWithNondroidCharacterToRelatedSiteWhenBattleIsInitiatedAtSystem() {
        var scn = GetScenario();
        var bast = scn.GetDSCard("bast");
        var trooper = scn.GetDSCard("trooper");
        var droid = scn.GetDSCard("droid");
        var ship = scn.GetDSCard("ship");
        var tatooine = scn.GetDSCard("tatooine");
        var xwing = scn.GetLSCard("xwing");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship, xwing);
        scn.BoardAsPassenger(ship, bast, trooper, droid);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(tatooine);
        scn.DSUseCardAction(bast, "Evacuate");
        scn.DSChooseCard(site);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(site, bast, trooper);
        assertTrue(scn.IsAboard(ship, droid));
    }

    @Test
    public void ChiefBastMayNotEvacuateWithOnlyADroid() {
        var scn = GetScenario();
        var bast = scn.GetDSCard("bast");
        var droid = scn.GetDSCard("droid");
        var ship = scn.GetDSCard("ship");
        var tatooine = scn.GetDSCard("tatooine");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship, xwing);
        scn.BoardAsPassenger(ship, bast, droid);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(tatooine);
        assertFalse(DSOffered(scn, bast));
    }
}
