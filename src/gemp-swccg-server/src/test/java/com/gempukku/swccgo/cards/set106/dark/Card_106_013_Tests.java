package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Dreadnaught-Class Heavy Cruiser */
public class Card_106_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("battery", "1_323"); // Turbolaser Battery
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "9_175"); // TIE Interceptor
                    put("tie3", "9_159"); // Obsidian 10
                    put("victory", "5_176"); // Obsidian 8
                    put("far", "5_175"); // Obsidian 7
                    put("card", "106_13"); // Dreadnaught-Class Heavy Cruiser
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DreadnaughtClassHeavyCruiserStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dreadnaught-Class Heavy Cruiser", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("card"), Icon.PILOT));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.PREMIUM);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DREADNAUGHT_CLASS_HEAVY_CRUISER);
        }});
    }
    @Test
    public void DreadnaughtClassHeavyCruiserPermanentPilotsProvideTotalAbilityOfTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
    }

    @Test
    public void DreadnaughtClassHeavyCruiserHoldsFourTIEs() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("far"));
        assertEquals(6, scn.GetPassengerCapacity(scn.GetDSCard("card")));
        scn.EnsureDSForcePile(10);
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("tie"), scn.GetDSCard("tie2"), scn.GetDSCard("tie3"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("far"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
        scn.DSDecided("");
    }

    @Test
    public void DreadnaughtClassHeavyCruiserTurbolaserBatteryDeploysAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("battery"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("battery"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("card"), scn.GetDSCard("battery")));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void DreadnaughtClassHeavyCruiserYourTIEsPresentAreEachPowerPlusOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tie"), scn.GetDSCard("victory"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("tie")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("tie"), scn.GetDSCard("victory"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("tie")));
        assertEquals(2, scn.GetPower(scn.GetDSCard("victory")));
        assertEquals(5, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tie"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("tie")));
    }
}
