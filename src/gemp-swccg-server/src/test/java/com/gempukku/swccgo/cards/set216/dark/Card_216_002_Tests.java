package com.gempukku.swccgo.cards.set216.dark;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_216_002_Tests {
	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("momaw", "1_20");
				}},
				new HashMap<>() {{
					put("scum", "6_149");
					put("chamber", "6_162");
					put("weequay", "6_131");
					put("alienMob1", "216_002");
					put("alienMob2", "216_002");
					put("cruiser", "7_304"); // Jabba's Space Cruiser
					put("rodian", "2_104"); // alien pilot
					put("nalHutta", "6_168");
					put("bespin", "5_164");
					put("downtownPlaza", "7_270"); // Cloud City: Downtown Plaza (Bespin)
					put("eastPlatform", "5_169"); // Cloud City: East Platform (Docking Bay)
					put("tatDb", "1_291"); // Tatooine: Docking Bay 94
					put("deathStar", "2_143"); // mobile system for without-hyperspeed
				}},
				10,
				10,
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
	public void AlienMobStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("alienMob1").getBlueprint();
		assertEquals("Alien Mob", card.getTitle());
		assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
	}

	@Test
	public void AlienMobAboardStarshipCannotHyperspeedToSystemWithAlienMobAtRelatedSite() {
		var scn = GetScenario();

		var alienMob1 = scn.GetDSCard("alienMob1");
		var alienMob2 = scn.GetDSCard("alienMob2");
		var cruiser = scn.GetDSCard("cruiser");
		var rodian = scn.GetDSCard("rodian");
		var nalHutta = scn.GetDSCard("nalHutta");
		var bespin = scn.GetDSCard("bespin");
		var downtownPlaza = scn.GetDSCard("downtownPlaza");

		scn.StartGame();

		scn.MoveLocationToTable(nalHutta);
		scn.MoveLocationToTable(bespin);
		scn.MoveLocationToTable(downtownPlaza);

		scn.MoveCardsToLocation(nalHutta, cruiser);
		scn.BoardAsPilot(cruiser, rodian);
		scn.BoardAsPassenger(cruiser, alienMob1);
		scn.MoveCardsToLocation(downtownPlaza, alienMob2);

		scn.DSActivateMaxForceAndPass();
		scn.SkipToPhase(Phase.MOVE);

		assertTrue(scn.DSMoveAvailable(cruiser));
		scn.DSUseCardAction(cruiser, "Move using hyperspeed");
		assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
		assertFalse(scn.DSHasCardChoiceAvailable(bespin));
	}

	@Test
	public void AlienMobAboardStarshipCanHyperspeedToSystemWithoutAlienMob() {
		var scn = GetScenario();

		var alienMob1 = scn.GetDSCard("alienMob1");
		var cruiser = scn.GetDSCard("cruiser");
		var rodian = scn.GetDSCard("rodian");
		var nalHutta = scn.GetDSCard("nalHutta");
		var bespin = scn.GetDSCard("bespin");

		scn.StartGame();

		scn.MoveLocationToTable(nalHutta);
		scn.MoveLocationToTable(bespin);

		scn.MoveCardsToLocation(nalHutta, cruiser);
		scn.BoardAsPilot(cruiser, rodian);
		scn.BoardAsPassenger(cruiser, alienMob1);

		scn.DSActivateMaxForceAndPass();
		scn.SkipToPhase(Phase.MOVE);

		assertTrue(scn.DSMoveAvailable(cruiser));
		scn.DSUseCardAction(cruiser, "Move using hyperspeed");
		assertTrue(scn.DSHasCardChoiceAvailable(bespin));
	}

	@Test
	public void AlienMobAboardStarshipCannotMoveWithoutHyperspeedToSystemWithAlienMobAtRelatedSite() {
		// Without-hyperspeed path: ship + Mob at Death Star orbiting Bespin must not
		// move to Bespin while another Alien Mob is at a Cloud City site.
		var scn = GetScenario();

		var alienMob1 = scn.GetDSCard("alienMob1");
		var alienMob2 = scn.GetDSCard("alienMob2");
		var cruiser = scn.GetDSCard("cruiser");
		var rodian = scn.GetDSCard("rodian");
		var deathStar = scn.GetDSCard("deathStar");
		var bespin = scn.GetDSCard("bespin");
		var downtownPlaza = scn.GetDSCard("downtownPlaza");

		scn.StartGame();

		scn.MoveLocationToTable(bespin);
		scn.MoveLocationToTable(deathStar);
		scn.MoveLocationToTable(downtownPlaza);
		deathStar.setSystemOrbited("Bespin");

		scn.MoveCardsToLocation(deathStar, cruiser);
		scn.BoardAsPilot(cruiser, rodian);
		scn.BoardAsPassenger(cruiser, alienMob1);
		scn.MoveCardsToLocation(downtownPlaza, alienMob2);

		scn.DSActivateMaxForceAndPass();
		scn.SkipToPhase(Phase.MOVE);

		// Only destination is Bespin; uniqueness removes it, so the without-hyperspeed action is omitted.
		assertFalse(scn.DSCardActionAvailable(cruiser, "Move without using hyperspeed"));
	}

	@Test
	public void AlienMobAboardStarshipCanMoveWithoutHyperspeedToSystemWithoutAlienMob() {
		var scn = GetScenario();

		var alienMob1 = scn.GetDSCard("alienMob1");
		var cruiser = scn.GetDSCard("cruiser");
		var rodian = scn.GetDSCard("rodian");
		var deathStar = scn.GetDSCard("deathStar");
		var bespin = scn.GetDSCard("bespin");

		scn.StartGame();

		scn.MoveLocationToTable(bespin);
		scn.MoveLocationToTable(deathStar);
		deathStar.setSystemOrbited("Bespin");

		scn.MoveCardsToLocation(deathStar, cruiser);
		scn.BoardAsPilot(cruiser, rodian);
		scn.BoardAsPassenger(cruiser, alienMob1);

		scn.DSActivateMaxForceAndPass();
		scn.SkipToPhase(Phase.MOVE);

		assertTrue(scn.DSCardActionAvailable(cruiser, "Move without using hyperspeed"));
		scn.DSUseCardAction(cruiser, "Move without using hyperspeed");
		assertTrue(scn.DSHasCardChoiceAvailable(bespin));
	}

	@Test
	public void AlienMobCannotDockingBayTransitToSystemWithAlienMobAtRelatedSite() {
		// System-changing relocate path: Mob at Tatooine DB must not transit to a
		// Cloud City docking bay while another Alien Mob is at a related Bespin site.
		var scn = GetScenario();

		var alienMob1 = scn.GetDSCard("alienMob1");
		var alienMob2 = scn.GetDSCard("alienMob2");
		var tatDb = scn.GetDSCard("tatDb");
		var eastPlatform = scn.GetDSCard("eastPlatform");
		var downtownPlaza = scn.GetDSCard("downtownPlaza");
		var bespin = scn.GetDSCard("bespin");

		scn.StartGame();

		scn.MoveLocationToTable(bespin);
		scn.MoveLocationToTable(downtownPlaza);
		scn.MoveLocationToTable(eastPlatform);
		scn.MoveLocationToTable(tatDb);

		scn.MoveCardsToLocation(tatDb, alienMob1);
		scn.MoveCardsToLocation(downtownPlaza, alienMob2);

		scn.DSActivateMaxForceAndPass();
		scn.SkipToPhase(Phase.MOVE);

		// Only other docking bay is in the Bespin system; uniqueness removes it, so transit is omitted.
		assertFalse(scn.DSCardActionAvailable(tatDb, "transit"));
	}

	@Test
	public void AlienMobDeployUniquenessStillBlocksSameSystem() {
		var scn = GetScenario();

		var alienMob1 = scn.GetDSCard("alienMob1");
		var alienMob2 = scn.GetDSCard("alienMob2");
		var downtownPlaza = scn.GetDSCard("downtownPlaza");
		var tatDb = scn.GetDSCard("tatDb");
		var bespin = scn.GetDSCard("bespin");

		scn.StartGame();

		scn.MoveLocationToTable(bespin);
		scn.MoveLocationToTable(downtownPlaza);
		scn.MoveLocationToTable(tatDb);

		scn.MoveCardsToLocation(downtownPlaza, alienMob1);
		scn.MoveCardsToDSHand(alienMob2);

		scn.DSActivateForceCheat(10);
		scn.SkipToPhase(Phase.DEPLOY);

		assertTrue(scn.DSCardPlayAvailable(alienMob2));
		scn.DSDeployCard(alienMob2);
		assertFalse(scn.DSHasCardChoiceAvailable(downtownPlaza));
		assertTrue(scn.DSHasCardChoiceAvailable(tatDb));
	}

	@Test
	public void AlienMobPlacesTopCardOfUsedPileOnForcePileAfterTheLastCardOfARetrieval() {
		//test1: offered once, with both cards retrieved; test2: the last card retrieved goes to the Force Pile
		var scn = GetScenario();
		var plaza = scn.GetDSCard("downtownPlaza");
		var mob = scn.GetDSCard("alienMob1");
		var first = scn.GetDSCard("deathStar");
		var last = scn.GetDSCard("cruiser");

		scn.StartGame();
		scn.gameState().setRep(VirtualTableScenario.DS, scn.GetDSCard("weequay"));
		scn.MoveLocationToTable(plaza);
		scn.MoveLocationToTable(scn.GetDSCard("chamber"));
		scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("scum")); // retrieves 2 Force when you initiate battle
		scn.MoveCardsToLocation(plaza, mob, scn.GetLSCard("momaw"));
		scn.MoveCardsToTopOfDSLostPile(last, first);
		scn.DSActivateForceCheat(4);
		scn.SkipToPhase(Phase.BATTLE);
		scn.DSInitiateBattle(plaza);
		for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(mob)); i++) {
			assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("response"));
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		assertEquals(0, scn.GetDSLostPileCount()); //test1
		scn.DSUseCardAction(mob, "Force Pile");
		scn.PassAllResponses();
		assertInZone(Zone.FORCE_PILE, last); //test2
		assertInZone(Zone.USED_PILE, first);
	}
}
