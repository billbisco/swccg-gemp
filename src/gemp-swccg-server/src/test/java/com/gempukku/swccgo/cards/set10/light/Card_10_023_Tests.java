package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Sorry About The Mess & Blaster Proficiency */
public class Card_10_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "10_23"); // Sorry About The Mess & Blaster Proficiency
                    put("trooper", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                    put("saber", "1_155"); // Jedi Lightsaber
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("vader", "1_168"); // Darth Vader
                    put("darkBlaster", "1_317"); // Imperial Blaster
                }},
                30, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SorryAboutTheMessBlasterProficiencyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sorry About The Mess & Blaster Proficiency", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your turn: a Rebel Trooper with the given weapon and Motti, who has a blaster, are at Chasm Walkway. */
    private VirtualTableScenario GetSetup(String weapon, Phase phase) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("motti"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard(weapon));
        scn.AttachCardsTo(scn.GetDSCard("motti"), scn.GetDSCard("darkBlaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(phase);
        return scn;
    }

    /** In a battle, the trooper has just targeted Motti with the weapon. */
    private VirtualTableScenario GetTargetedInBattle(String weapon) {
        var scn = GetSetup(weapon, Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassForceUseResponses();
        return scn;
    }

    private boolean IsHitWithProficiency(int destiny) {
        var scn = GetTargetedInBattle("blaster");
        scn.DSPass();
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        return scn.GetDSCard("motti").isHit();
    }

    @Test
    public void SorryAboutTheMessAndBlasterProficiencyAddsThreeToTotalWeaponDestinyOfYourBlaster() {
        assertTrue(IsHitWithProficiency(1));
        assertFalse(IsHitWithProficiency(0));
    }

    @Test
    public void SorryAboutTheMessAndBlasterProficiencyDoesNotAddToLightsaber() {
        var scn = GetTargetedInBattle("saber");
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    /** The trooper has hit Motti in a battle and you may respond. */
    private VirtualTableScenario GetMottiHit() {
        var scn = GetTargetedInBattle("blaster");
        scn.PrepareLSDestiny(5);
        scn.DSPass();
        scn.LSPass();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        scn.DSPass();
        return scn;
    }

    @Test
    public void SorryAboutTheMessAndBlasterProficiencyPlacesJustHitCharacterInLostPileForOneLostForce() {
        var scn = GetMottiHit();
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("motti"));
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    /** Your control phase: the trooper fires the blaster at Motti through the Interrupt. */
    private VirtualTableScenario GetFiredInControlPhase(int destiny) {
        var scn = GetSetup("blaster", Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("darkBlaster")));
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PrepareLSDestiny(destiny);
        scn.PassCardPlayResponses();
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void SorryAboutTheMessAndBlasterProficiencyFiresYourWeaponInYourControlPhaseAndHitTargetIsLost() {
        var scn = GetFiredInControlPhase(4);
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("motti"));
    }

    @Test
    public void SorryAboutTheMessAndBlasterProficiencyFiredWeaponThatMissesDoesNotMakeTargetLost() {
        var scn = GetFiredInControlPhase(3);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("motti"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void SorryAboutTheMessAndBlasterProficiencyFiresWeaponOnlyInYourControlPhase() {
        var scn = GetSetup("blaster", Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
