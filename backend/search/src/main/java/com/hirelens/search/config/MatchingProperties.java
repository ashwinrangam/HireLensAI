package com.hirelens.search.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hirelens.matching")
public class MatchingProperties {

    private Weights weights = new Weights();
    private int topNDefault = 20;

    public Weights getWeights() {
        return weights;
    }

    public void setWeights(Weights weights) {
        this.weights = weights;
    }

    public int getTopNDefault() {
        return topNDefault;
    }

    public void setTopNDefault(int topNDefault) {
        this.topNDefault = topNDefault;
    }

    public static class Weights {
        private int skills = 30;
        private int experience = 20;
        private int domain = 15;
        private int location = 15;
        private int salary = 10;
        private int vector = 10;

        public int getSkills() {
            return skills;
        }

        public void setSkills(int skills) {
            this.skills = skills;
        }

        public int getExperience() {
            return experience;
        }

        public void setExperience(int experience) {
            this.experience = experience;
        }

        public int getDomain() {
            return domain;
        }

        public void setDomain(int domain) {
            this.domain = domain;
        }

        public int getLocation() {
            return location;
        }

        public void setLocation(int location) {
            this.location = location;
        }

        public int getSalary() {
            return salary;
        }

        public void setSalary(int salary) {
            this.salary = salary;
        }

        public int getVector() {
            return vector;
        }

        public void setVector(int vector) {
            this.vector = vector;
        }

        public int total() {
            return skills + experience + domain + location + salary + vector;
        }
    }
}
