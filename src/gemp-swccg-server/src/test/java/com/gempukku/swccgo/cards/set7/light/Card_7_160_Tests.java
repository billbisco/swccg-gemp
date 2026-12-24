package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_160_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("landosBlasterRifle", "7_160");
                    put("lando", "5_5");
                    put("luke", "1_19");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("atst", "8_172");
                    put("pilot", "8_91");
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
    public void LandosBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("landosBlasterRifle").getBlueprint();

        assertEquals("Lando's Blaster Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LANDOS_BLASTER_RIFLE);
        }});
    }

    /** Fires at the target in a battle, with the given weapon destiny. */
    private void Fire(VirtualTableScenario scn, PhysicalCardImpl shooter, PhysicalCardImpl target, int destiny) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), shooter, target, scn.GetDSCard("stormtrooper"));
        if (target == scn.GetDSCard("atst")) {
            scn.BoardAsPilot(target, scn.GetDSCard("pilot"));
        }
        scn.AttachCardsTo(shooter, scn.GetLSCard("landosBlasterRifle"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("landosBlasterRifle"), "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void LandosBlasterRifleDeploysFreeOnLandoOrForThreeForceOnYourOtherWarrior() {
        //test1: not on a non-warrior
        //test2: 3 Force on Luke
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var threepio = scn.GetLSCard("threepio");
        var landosBlasterRifle = scn.GetLSCard("landosBlasterRifle");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando, luke, threepio);
        scn.MoveCardsToLSHand(landosBlasterRifle);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(landosBlasterRifle);
        assertTrue(scn.LSHasCardChoicesAvailable(lando, luke));
        assertTrue(scn.LSHasCardChoiceNotAvailable(threepio)); //test1
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, landosBlasterRifle));
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void LandosBlasterRifleDeploysFreeOnLandoWithNoForce() {
        //test1: with an empty Force Pile only Lando may be chosen
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var landosBlasterRifle = scn.GetLSCard("landosBlasterRifle");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando, luke);
        scn.MoveCardsToLSHand(landosBlasterRifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(landosBlasterRifle);
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke)); //test1
        scn.LSChooseCard(lando);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(lando, landosBlasterRifle));
    }

    @Test
    public void LandosBlasterRifleMakesACharacterTargetedByLandoPowerMinusTwoEvenIfMissed() {
        //test1: 5 + 1 is not more than 6
        //test2: power -2 for remainder of turn
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var vader = scn.GetDSCard("vader");

        Fire(scn, lando, vader, 5);
        assertFalse(vader.isHit()); //test1
        assertEquals(4, scn.GetPower(vader)); //test2
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToDSTurn();
        assertEquals(6, scn.GetPower(vader));
    }

    @Test
    public void LandosBlasterRifleHitsIfDestinyPlusOneIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var vader = scn.GetDSCard("vader");

        Fire(scn, lando, vader, 6);
        assertTrue(vader.isHit());
        assertEquals(4, scn.GetPower(vader));
    }

    @Test
    public void LandosBlasterRifleDoesNotReducePowerWhenFiredBySomeoneElse() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        Fire(scn, luke, vader, 6);
        assertTrue(vader.isHit());
        assertEquals(6, scn.GetPower(vader));
    }

    @Test
    public void LandosBlasterRifleMayTargetAVehicleWithoutReducingItsPower() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var atst = scn.GetDSCard("atst");

        Fire(scn, lando, atst, 0);
        assertFalse(atst.isHit());
        assertEquals(3 + 2, scn.GetPower(atst)); // AT-ST Pilot adds 2
    }
}
