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

public class Card_7_158_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rifle", "7_158");
                    put("echo", "3_6");
                    put("luke", "1_19");
                    put("cantina", "1_128");
                    put("threepio", "1_5");
                    put("mess", "2_57");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("bantha", "1_307");
                    put("wart", "7_213");
                    put("tarkin", "1_179");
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
    public void EchoBaseTrooperRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rifle").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    /** Light Side deploys the rifle on this character for exactly this much Force. */
    private void LSDeploysRifleOn(VirtualTableScenario scn, PhysicalCardImpl bearer, int cost) {
        var rifle = scn.GetLSCard("rifle");
        var echo = scn.GetLSCard("echo");
        var luke = scn.GetLSCard("luke");
        var threepio = scn.GetLSCard("threepio");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, echo, threepio);
        scn.MoveCardsToLSHand(rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(rifle);
        assertTrue(scn.LSHasCardChoicesAvailable(luke, echo));
        assertFalse(scn.LSHasCardChoiceAvailable(threepio));
        scn.LSChooseCard(bearer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bearer, rifle));
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void EchoBaseTrooperRifleDeploysOnYourWarriorForThreeForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        LSDeploysRifleOn(scn, luke, 3);
    }

    @Test
    public void EchoBaseTrooperRifleDeploysFreeOnYourEchoBaseTrooper() {
        var scn = GetScenario();
        var echo = scn.GetLSCard("echo");

        scn.StartGame();
        LSDeploysRifleOn(scn, echo, 0);
    }

    /** The shooter, in a battle at the Marketplace, fires at the target there with this destiny for this much Force. */
    private void Fires(VirtualTableScenario scn, PhysicalCardImpl shooter, PhysicalCardImpl target, int destiny, int cost) {
        var rifle = scn.GetLSCard("rifle");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, shooter, trooper, target);
        scn.AttachCardsTo(shooter, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(rifle);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void EchoBaseTrooperRifleHitsCharacterWhenDestinyPlusOneExceedsDefenseValueForTwoForce() {
        var scn = GetScenario();
        //test1: 6 + 1 against Vader's 6
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        Fires(scn, luke, vader, 6, 2);
        assertTrue(vader.isHit()); //test1
    }

    @Test
    public void EchoBaseTrooperRifleMissesCharacterWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        //test1: 5 + 1 against Vader's 6
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        Fires(scn, luke, vader, 5, 2);
        assertFalse(vader.isHit()); //test1
    }

    @Test
    public void EchoBaseTrooperRifleCostsOnlyOneForceWhenFiredByEchoBaseTrooper() {
        var scn = GetScenario();
        var echo = scn.GetLSCard("echo");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        Fires(scn, echo, vader, 6, 1);
    }

    @Test
    public void EchoBaseTrooperRifleTargetsVehicle() {
        var scn = GetScenario();
        //test1: 2 + 1 against the bantha's maneuver of 2
        var luke = scn.GetLSCard("luke");
        var bantha = scn.GetDSCard("bantha");

        scn.StartGame();
        Fires(scn, luke, bantha, 2, 2);
        assertTrue(bantha.isHit()); //test1
    }

    @Test
    public void EchoBaseTrooperRifleCannotTargetCharacterAtOtherSiteInBattle() {
        var scn = GetScenario();
        //test1: the trooper is a target, Vader at the Chasm Walkway is not
        var rifle = scn.GetLSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, luke, trooper, tarkin);
        scn.MoveCardsToLocation(chasm, vader);
        scn.AttachCardsTo(luke, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(rifle);
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, tarkin)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(vader));
    }

    /** Light Side plays Sorry About The Mess to fire Luke's rifle in the control phase, with this target there. */
    private void SorryAboutTheMess(VirtualTableScenario scn, PhysicalCardImpl where, PhysicalCardImpl target) {
        var rifle = scn.GetLSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var cantina = scn.GetLSCard("cantina");
        var mess = scn.GetLSCard("mess");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.AttachCardsTo(luke, rifle);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLSHand(mess);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(where, target);
        scn.PrepareLSDestiny(7);
        scn.LSPlayCard(mess);
        scn.LSChooseCard(rifle);
        scn.PassAllResponsesUntil("");
    }

    @Test
    public void EchoBaseTrooperRifleTargetsCharacterAtAdjacentSite() {
        var scn = GetScenario();
        //test1: Vader at the adjacent Cantina and the trooper here, not Tarkin at the Chasm Walkway
        var cantina = scn.GetLSCard("cantina");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLocation(chasm, tarkin);
        SorryAboutTheMess(scn, cantina, vader);
        assertTrue(scn.LSHasCardChoicesAvailable(vader, trooper));
        assertFalse(scn.LSHasCardChoiceAvailable(tarkin)); //test1
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, vader);
    }

    @Test
    public void EchoBaseTrooperRifleTargetsCreature() {
        var scn = GetScenario();
        //test1: 7 + 1 against the Rock Wart's defense value
        var trooper = scn.GetDSCard("trooper");
        var wart = scn.GetDSCard("wart");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper);
        SorryAboutTheMess(scn, site, wart);
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, wart));
        scn.LSChooseCard(wart);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, wart); //test1
    }
}
