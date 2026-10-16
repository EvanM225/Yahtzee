/*Braden Hughes & Evan M
  3/5/24
  Period 4
  The class will also the dice values to be stored for a player and then accurately update their score
  according to these values and what category they choose.*/

import java.util.Arrays;

public class YahtzeePlayers
{
	//create instance variables
		private String[] categories = new String[18];
		private String[] scores = new String[18];
		private int[] dice = {0,0,0,0,0};
		private boolean[] reRoll = new boolean[dice.length];
		private boolean[] catUsed = new boolean[categories.length];
		private boolean bonusAdded = false;
		private int totalScore = 0;
		private int category = -1;
		private final int NUMROLLS;

	//Constructor
		public YahtzeePlayers(String name, String[] categories, int NUMROLLS)
		{
			this.categories = categories;
			this.NUMROLLS = NUMROLLS;

			scores[0] = name;
			//for loop -- setting default values for the scores to avoid a null error
			for(int i=1; i<scores.length; i++)
			{
				scores[i] = "0";
			}
		}

	//Accessor Methods
		public String getScores(int i) {return scores[i]; }

		public int getChoice() {return category;}

		public int getSetDice(int i) {return dice[i];}

		public String getName() {return scores[0];}

		//Creating two different getUsed to specify uses needed for the Scorecard and Dice GUIS
		public boolean getUsedTotal(int i) {return catUsed[i];}

		public boolean getUsedOptions(int i) {
			//if else statement -- determining if i is upper or lower section to send the correct category
			if (i > 6)
				return catUsed[i+2];
			else
				return catUsed[i];
		}

	//Mutator Methods
		public void setChoice(int category) {this.category = category;}

		public void setReRoll(boolean[] reRoll) {this.reRoll = reRoll;}

	/*The method is used to find where to add to the score at and calculate the correct value for it.
	Also seperates it by upper and lower section to be able to find the upper bonus*/
		public void addToScore()
		{
			//if else if statement -- used to find the sum of the upper section then the lower section
			if (category <= 6){
				//add up all the dice that is equal to the category number
				int total = 0;

				//for loop -- used to go through all the dice
				for(int i=0; i<dice.length; i++)
				{

					//if statement -- finding the total amount of dice equal to the choice
					if(dice[i] == category){
						total += category;
					}
				}

				//add that number to the list for that category, upper total, and total
					changeScores(category, total);
					//used to display a score of 0 for the totals if needed. Mainly for making it always have the totals display
					//after the first score is added.
					catUsed[7] = true;
					catUsed[17] = true;
			//lower list
			}else if (category > 6){
				//3 of a kind
				//if else if statements -- finding the scores for the lower section of the scorecard
				if(category == 7)
				{
					//if statement -- finding the values for 3 of a kind. If not 3 of a kind then 0 is set to the score.
					if(amountOfDuplicates(dice, 3, false))
					{
						changeScores(category, 0);
					}
					else{
						scores[category+2] = "0";
						setTrue();
					}
				}

				//4 of a kind
					else if(category == 8)
					{
						//if statement -- finding the values for 4 of a kind. If not 4 of a kind then 0 is set to the score.
						if(amountOfDuplicates(dice, 4, false))
						{
							changeScores(category, 0);
						}else{
						 scores[category + 2] = "0";
						 setTrue();
					 }

					}

				//full house
					else if(category == 9)
					{
						//if statement -- finding the values for Full House. If not Full House then 0 is set to the score.
						if(amountOfDuplicates(dice, 3, true))
						{
							changeSetScores(category, 25);
						}
						else{
							scores[category+2] = "0";
							setTrue();
						}
					}

				//small straight
					else if(category == 10)
					{
						int[] tempArray = new int[dice.length];

						//for loop -- copying the tempArray from the values of the diceArray without making a reference to it
						for(int i=0; i<dice.length; i++)
							tempArray[i] = dice[i];

						Arrays.sort(tempArray);

						//if statement -- finding if the dice represent a small straight. If not then the score is set to 0
						if(countSequence(tempArray, 3))
						{
							changeSetScores(category, 30);
						}
						else{
							scores[category+2] = "0";
							setTrue();
						}

					}

				//large straight
					else if(category == 11)
					{
						int[] tempArray = new int[dice.length];

						//for loop -- copying the tempArray from the values of the diceArray without making a reference to it
						for(int i=0; i<dice.length; i++)
							tempArray[i] = dice[i];

						Arrays.sort(tempArray);

						//if statement -- trying to find if the dice follow a large straight. If not then 0 is set to the score
						if(countSequence(tempArray, 4))
						{
							changeSetScores(category, 40);
						}
						else{
							scores[category+2] = "0";
							setTrue();
						}
					}

				//yahtzee
					else if(category == 12)
					{
						boolean yahtzee = true;
						int val = 0;

						val = dice[0];
						//for loop -- finding if the dice represent a yahtzee
						for(int i=0; i<dice.length; i++)
							//if statement -- if a dice is not equal to the 1st dice then sets yahtzee to false to give a score of 0
							if(dice[i] != val)
							{
								yahtzee = false;
								break;
							}

						//if statement -- setting the score to 50 if it is a yahtzee otherwise setting it to 0
						if(yahtzee)
							changeSetScores(category, 50);
						else{
							scores[category+2] = "0";
							setTrue();
						}
					}

				//chance
					else if(category == 13)
					{
						int total = 0;

						//for loop -- finding the sum of the dice
						for(int i=0; i<dice.length; i++)
							total += dice[i];

						changeScores(category, 0);
					}
				catUsed[16] = true;
				catUsed[17] = true;
			}
		}//ends addToScore method


		/*The method will count how many dice are in a sequence to see if it meets the needed requirements
		@Param temp -- temportary array holding the dice values as not to alter the current dice values
		@Param countNeeded -- represents how many have to be in a sequence before true is returned
		@Return true/false -- true when the temp holds the needed sequence and false otherwise*/
		private boolean countSequence(int[] temp, int countNeeded)
		{
			int count = 0;

			//for loop -- finding how many numbers are in a sequence from the dice
			for(int i=0; i<temp.length-1; i++)
			{
				//if statement -- adding to count if it is a sequence
				if(temp[i+1] == (temp[i]+1))
					count++;
			}

			//if statement -- when the count is correct or higher true will be returned.
			if(count >= countNeeded)
				return true;

			return false;
		}

	/*The method adds up all the dice to get their value.
	@Param temp -- temp array holding the dice values so it does not get accidentally altered
	@return total -- returns the total of the dice*/
		private int addAllDiceUp(int[] temp)
		{
			int total = 0;
			//for loop -- getting the value of all the dice
			for(int i=0; i<temp.length; i++)
				total+= temp[i];

			return total;
		}
	/*The method sees how many of the same dice there are for mamy of the lower score options
	@Param countNeeded -- the amount of similar dice needed to get a score
	@Param fullHouse -- determining if the method is finding the full hourse value or not
	@Return true/false -- true when score can be applied and false when it cannot be (Resulting in 0)*/
	//count amount of duplicates needed are there
		private boolean amountOfDuplicates(int[] dice, int countNeeded, boolean fullHouse)
		{
			int[] tempArray = new int[5];
			int[] nums = new int[7];

			//for loop -- creating a temp array of the dice
			for(int i=0; i<dice.length; i++)
				tempArray[i] = dice[i];

			Arrays.sort(tempArray);

			//for loop -- finding how many of the individual dice values there are
			for(int i=0; i<tempArray.length; i++)
			{
				//if else if statement -- finding the amount of face values of the dice for later use
				if(dice[i] == 1)
					nums[1]++;
				else if(dice[i] == 2)
					nums[2]++;
				else if(dice[i] == 3)
					nums[3]++;
				else if(dice[i] == 4)
					nums[4]++;
				else if(dice[i] == 5)
					nums[5]++;
				else if(dice[i] == 6)
					nums[6]++;
			}

			//if else statement -- determining if the conditions are met for full house/non full house for getting score or 0
			if(!fullHouse)
			{
				//for loop -- finding if the amount of a dice is enough to get a score and returning true if it is
				for(int i=1; i<nums.length; i++)
				{
					if(nums[i] >= countNeeded)
						return true;
				}

				return false;
			}
			else
			{
				Arrays.sort(nums);

				//if statement -- finding if there is a full house and returning true if it is
				if(nums[nums.length-1] == 3 && nums[nums.length-2] == 2)
				{
					return true;
				}

				return false;
			}
		}
		/*The method randomly generates the dice as if to simulate rolling them*/
		public void diceRoll(){
			//for loop -- going through all the dice to roll them
			for (int i = 0; i < dice.length; i++){
				//if statement -- not rerolling a dice if it has been selected to be kept
				if (!reRoll[i])
					dice[i] =  (int)(Math.random()*6+1);
			}
		}
		/*Resetting the boolean values for the dice after a roll is complete to make the user re-determine what dice, if any,
		is going to be kept*/
		public void resetDice(){
			for (int i = 0; i < reRoll.length; i++)
				reRoll[i] = false;
		}
		/*The method changes the scores to reflect their current values and makes the category used so that it cannot be done again
		by the same plater
		@Param category -- current choice by the user
		@Param total -- total of the dice*/
		public void changeScores(int category, int total){
			//if else if statement -- determining how to add the score based off the given choice
			if (category <= 6){
				scores[category] = Integer.toString(Integer.parseInt(scores[category]) + total);
				scores[7] = Integer.toString(Integer.parseInt(scores[7]) + total);
				scores[17] = Integer.toString(Integer.parseInt(scores[17]) + total);
				catUsed[category] = true;

				//if statement -- finding if the player has reached the upper bonus yet
				if(!bonusAdded && Integer.parseInt(scores[7]) >= 63)
				{
					scores[8] = "35";
					scores[17] = Integer.toString(Integer.parseInt(scores[17]) + 35);
					bonusAdded = true;
				}

			}else if (category > 6){
				scores[category+2] = Integer.toString(addAllDiceUp(dice));
				scores[16] = Integer.toString(Integer.parseInt(scores[16]) + addAllDiceUp(dice));
				scores[17] = Integer.toString(Integer.parseInt(scores[17]) + addAllDiceUp(dice));
				catUsed[category+2] = true;
			}
		}

		/*The method is used to set the categories that have a set score to them
		@Param cateogry -- used picked choice
		@Param score -- the socre added if the condition is met*/
		public void changeSetScores(int category, int score){
			scores[category+2] = Integer.toString(score);
			scores[16] = Integer.toString(Integer.parseInt(scores[16]) + score);
			scores[17] = Integer.toString(Integer.parseInt(scores[17]) + score);
			catUsed[category+2] = true;
		}

		/*The method is used to set the lower scores values to be true so that it can be marked as used
		when the setScore is equal to 0*/
		public void setTrue(){
			catUsed[category+2] = true;
		}

}//ends class