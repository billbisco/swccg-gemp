package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Laudica */
public class Card_6_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_25"); // Laudica
                    put("blaster", "1_152"); // Blaster
                    put("rifle", "1_153"); // Blaster Rifle
                    put("heavyPistol", "1_154"); // Han's Heavy Blaster Pistol
                    put("corellian", "2_6"); // Corellian
                    put("mirax", "10_12"); // Mirax Terrik
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("veers", "3_87"); // General Veers
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LaudicaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Laudica", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LAUDICA);
        }});
    }

    /** This player initiates a battle at Marketplace, where Luke and Veers are; Laudica is there or at Chasm Walkway. */
    private VirtualTableScenario GetBattleScenario(boolean darkInitiates, boolean laudicaInBattle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("veers"));
        scn.MoveCardsToLocation(laudicaInBattle ? site : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        if (darkInitiates)
            scn.SkipToDSTurn(Phase.BATTLE);
        else
            scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("blaster"), scn.GetLSCard("rifle"), scn.GetLSCard("heavyPistol"));
        if (darkInitiates) {
            scn.DSInitiateBattle(site);
        }
        else
            scn.LSInitiateBattle(site);
        return scn;
    }

    @Test
    public void LaudicaMayReactByDeployingANonUniqueBlasterOnHerselfForFree() {
        var scn = GetBattleScenario(true, true);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("rifle"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("card"), scn.GetLSCard("rifle")));
        assertEquals(force, scn.GetLSForcePileCount());
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void LaudicaReactIsOptional() {
        var scn = GetBattleScenario(true, true);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("rifle"), scn.GetLSCard("blaster"));
    }

    @Test
    public void LaudicaMayNotReactWhenNotInTheBattle() {
        var scn = GetBattleScenario(true, false);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void LaudicaMayNotReactToYourOwnBattle() {
        var scn = GetBattleScenario(false, true);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    /** The Force used to transfer a blaster rifle (deploy 2) from Luke to Laudica, with this other character present. */
    private int GetTransferCost(String other, boolean otherPresent, boolean laudicaPresent) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("mirax"));
        scn.MoveCardsToLocation(laudicaPresent ? site : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        if (other != null)
            scn.MoveCardsToLocation(otherPresent ? site : scn.GetLSStartingLocation(), scn.GetLSCard(other));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Transfer");
        scn.LSChooseCard(scn.GetLSCard("mirax"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("mirax"), scn.GetLSCard("rifle")));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LaudicaLetsYourCharacterWeaponsTransferForFreeWhenPresentWithYourNonUniqueCorellian() {
        assertEquals(0, GetTransferCost("corellian", true, true));
    }

    @Test
    public void LaudicaDoesNotMakeTransferFreeWithOnlyAUniqueCorellian() {
        assertEquals(2, GetTransferCost(null, false, true));
    }

    @Test
    public void LaudicaDoesNotMakeTransferFreeWhenApartFromTheCorellianOrTheWeapon() {
        assertEquals(2, GetTransferCost("corellian", false, true));
        assertEquals(2, GetTransferCost("corellian", true, false));
    }
}
